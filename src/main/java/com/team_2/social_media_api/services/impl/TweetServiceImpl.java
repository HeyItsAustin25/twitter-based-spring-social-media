package com.team_2.social_media_api.services.impl;

import com.team_2.social_media_api.dtos.*;
import com.team_2.social_media_api.entities.Hashtag;
import com.team_2.social_media_api.entities.Tweet;
import com.team_2.social_media_api.entities.User;
import com.team_2.social_media_api.exceptions.BadRequestException;
import com.team_2.social_media_api.exceptions.NotAuthorizedException;
import com.team_2.social_media_api.exceptions.NotFoundException;
import com.team_2.social_media_api.mappers.TweetMapper;
import com.team_2.social_media_api.mappers.UserMapper;
import com.team_2.social_media_api.repositories.HashtagRepository;
import com.team_2.social_media_api.repositories.TweetRepository;
import com.team_2.social_media_api.repositories.UserRepository;
import com.team_2.social_media_api.services.TweetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final TweetMapper tweetMapper;
    private final UserMapper userMapper;

    private static final Pattern MENTION_PATTERN = Pattern.compile("@(\\w+)");
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#(\\w+)");

    private Tweet getActiveById(Long id) {
        Tweet tweet = tweetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found."));
        if (tweet.isDeleted()) {
            throw new BadRequestException("Tweet is inactive.");
        }
        return tweet;
    }

    private User validateUser(CredentialsDto credentials) {
        if (credentials == null) {
            throw new BadRequestException("Credentials required.");
        }
        User user = userRepository.findByCredentials_Username(credentials.getUsername())
                .orElseThrow(() -> new NotAuthorizedException("User not found."));
        if (!user.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid password.");
        }
        if (user.isDeleted()) {
            throw new NotAuthorizedException("User is deleted or inactive.");
        }
        return user;
    }

    private void processTweetContent(Tweet tweet) {
        String content = tweet.getContent();
        if (content == null || content.isBlank()) return;

        Matcher mentionMatcher = MENTION_PATTERN.matcher(content);
        while (mentionMatcher.find()) {
            String username = mentionMatcher.group(1);
            userRepository.findByCredentials_Username(username)
                    .ifPresent(user -> tweet.getMentions().add(user));
        }

        Matcher hashtagMatcher = HASHTAG_PATTERN.matcher(content);
        while (hashtagMatcher.find()) {
            String label = hashtagMatcher.group(1).toLowerCase();

            Hashtag hashtag = hashtagRepository.findByLabelIgnoreCase(label)
                    .orElseGet(() -> {
                        Hashtag newTag = new Hashtag();
                        newTag.setLabel(label);
                        newTag.setFirstUsed(LocalDateTime.now());
                        return newTag;
                    });

            hashtag.setLastUsed(LocalDateTime.now());
            hashtagRepository.saveAndFlush(hashtag);
            tweet.getHashtags().add(hashtag);
        }
    }

    @Override
    public List<TweetResponseDto> getAllTweets() {
        return tweetRepository.findAllByDeletedFalseOrderByPostedDesc()
                .stream()
                .map(tweetMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto requestDto) {
        if (requestDto == null || requestDto.getCredentials() == null || requestDto.getContent() == null) {
            throw new BadRequestException("Tweet content and credentials required.");
        }

        User author = validateUser(requestDto.getCredentials());
        Tweet tweet = new Tweet();
        tweet.setAuthor(author);
        tweet.setContent(requestDto.getContent());
        tweet.setPosted(LocalDateTime.now());
        tweet.setDeleted(false);

        processTweetContent(tweet);

        Tweet saved = tweetRepository.saveAndFlush(tweet);
        return tweetMapper.entityToDto(saved);
    }

    @Override
    public TweetResponseDto getTweetById(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Tweet not found."));
        return tweetMapper.entityToDto(tweet);
    }

    @Override
    public TweetResponseDto deleteTweet(Long id, CredentialsDto credentialsDto) {
        Tweet tweet = getActiveById(id);
        User author = tweet.getAuthor();

        if (!author.getCredentials().getUsername().equals(credentialsDto.getUsername()) ||
                !author.getCredentials().getPassword().equals(credentialsDto.getPassword())) {
            throw new NotAuthorizedException("Invalid credentials.");
        }

        TweetResponseDto beforeDelete = tweetMapper.entityToDto(tweet);
        tweet.setDeleted(true);
        tweetRepository.saveAndFlush(tweet);

        return beforeDelete;
    }

    @Override
    public TweetResponseDto repostTweet(Long id, CredentialsDto credentialsDto) {
        Tweet tweet = getActiveById(id);
        User repostAuthor = validateUser(credentialsDto);

        if (tweet.isDeleted()) {
            throw new BadRequestException("Tweet is deleted.");
        }

        Tweet repost = new Tweet();
        repost.setAuthor(repostAuthor);
        repost.setRepostOf(tweet);
        repost.setContent(null);
        repost.setPosted(LocalDateTime.now());
        repost.setDeleted(false);

        tweetRepository.saveAndFlush(repost);
        return tweetMapper.entityToDto(repost);
    }

    @Override
    public void likeTweet(Long id, CredentialsDto credentialsDto) {
        User user = validateUser(credentialsDto);
        Tweet tweet = getActiveById(id);

        if (!tweet.getLikedBy().contains(user)) {
            tweet.getLikedBy().add(user);
            tweetRepository.saveAndFlush(tweet);
        }
    }

    @Override
    public TweetResponseDto replyToTweet(Long id, TweetRequestDto requestDto) {
        Tweet parent = getActiveById(id);
        User author = validateUser(requestDto.getCredentials());

        Tweet reply = new Tweet();
        reply.setAuthor(author);
        reply.setContent(requestDto.getContent());
        reply.setInReplyTo(parent);
        reply.setPosted(LocalDateTime.now());
        reply.setDeleted(false);

        processTweetContent(reply);

        Tweet savedReply = tweetRepository.saveAndFlush(reply);
        return tweetMapper.entityToDto(savedReply);
    }

    @Override
    public List<UserResponseDto> getLikes(Long id) {
        Tweet tweet = getActiveById(id);
        return tweet.getLikedBy().stream()
                .filter(u -> !u.isDeleted())
                .map(userMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TweetResponseDto> getReplies(Long id) {
        Tweet tweet = getActiveById(id);
        return tweetRepository.findAllByInReplyToAndDeletedFalse(tweet).stream()
                .map(tweetMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ContextDto getTweetContext(Long id) {
        Tweet target = getActiveById(id);

        List<Tweet> before = new ArrayList<>();
        Tweet current = target.getInReplyTo();
        while (current != null) {
            if (!current.isDeleted()) before.add(current);
            current = current.getInReplyTo();
        }
        Collections.reverse(before);

        List<Tweet> after = recursiveReplies(target);

        ContextDto context = new ContextDto();
        context.setTarget(tweetMapper.entityToDto(target));
        context.setBefore(tweetMapper.entitiesToDtos(before));
        context.setAfter(tweetMapper.entitiesToDtos(after));

        return context;
    }

    private List<Tweet> recursiveReplies(Tweet tweet) {
        List<Tweet> replies = new ArrayList<>();
        for (Tweet reply : tweet.getReplies()) {
            if (!reply.isDeleted()) replies.add(reply);
            replies.addAll(recursiveReplies(reply));
        }
        return replies;
    }
}