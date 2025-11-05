package com.team_2.social_media_api.services.impl;

import com.team_2.social_media_api.dtos.*;
import com.team_2.social_media_api.entities.Profile;
import com.team_2.social_media_api.entities.Tweet;
import com.team_2.social_media_api.entities.User;
import com.team_2.social_media_api.exceptions.BadRequestException;
import com.team_2.social_media_api.exceptions.NotAuthorizedException;
import com.team_2.social_media_api.exceptions.NotFoundException;
import com.team_2.social_media_api.mappers.TweetMapper;
import com.team_2.social_media_api.mappers.UserMapper;
import com.team_2.social_media_api.repositories.TweetRepository;
import com.team_2.social_media_api.repositories.UserRepository;
import com.team_2.social_media_api.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;


    private User getActiveByUsername(String username) {
        User user = userRepository.findByCredentials_Username(username)
                .orElseThrow(() -> new NotFoundException("User with that username doesn't exist."));

        if (user.isDeleted()) {
            throw new BadRequestException("User with that username is inactive.");
        }

        return user;
    }

    private void requireNonNull(Object field, String message) {
        if (field == null) {
            throw new BadRequestException(message);
        }
    }

    private void verifyCredentials(User user, CredentialsDto credentials) {

        if (credentials == null) {
            throw new NotAuthorizedException("Credentials required.");
        }

        if (!Objects.equals(credentials.getUsername(), user.getCredentials().getUsername())) {
            throw new NotAuthorizedException("Incorrect username for that account.");
        }

        if (!Objects.equals(credentials.getPassword(), user.getCredentials().getPassword())) {
            throw new NotAuthorizedException("Incorrect password for that account.");
        }
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {

        if (userRequestDto.getCredentials() == null) {
            throw new BadRequestException("Credentials are required");
        }

        if (userRequestDto.getProfile() == null) {
            throw new BadRequestException("Profile information is required");
        }

        requireNonNull(userRequestDto.getCredentials().getUsername(), "User must enter a username.");
        requireNonNull(userRequestDto.getCredentials().getPassword(), "User must enter a password.");
        requireNonNull(userRequestDto.getProfile().getFirstName(), "User must enter their first name.");
        requireNonNull(userRequestDto.getProfile().getLastName(), "User must enter their last name.");
        requireNonNull(userRequestDto.getProfile().getEmail(), "User must enter their email.");
        requireNonNull(userRequestDto.getProfile().getPhone(), "User must enter their phone number.");

        Optional<User> optionalUser = userRepository.findByCredentials_Username(userRequestDto.getCredentials().getUsername());
        User user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            if (!user.isDeleted()) {
                throw new BadRequestException("User with this username already exists.");
            }
            user.setDeleted(false);
            if (user.getTweets() != null) {
                for (Tweet tweet : user.getTweets()) {
                    tweet.setDeleted(false);
                }
            }
        } else {
            user = userMapper.dtoToEntity(userRequestDto);
        }

        user = userRepository.saveAndFlush(user);

        return userMapper.entityToDto(user);

    }

    @Override
    public UserResponseDto updateProfile(String username, UserRequestDto userRequestDto) {

        User user = getActiveByUsername(username);

        verifyCredentials(user, userRequestDto.getCredentials());

        ProfileDto newProfile = userRequestDto.getProfile();

        if (newProfile != null) {

            Profile existingProfile = user.getProfile();

            if (newProfile.getFirstName() != null) {
                existingProfile.setFirstName(newProfile.getFirstName());
            }

            if (newProfile.getLastName() != null) {
                existingProfile.setLastName(newProfile.getLastName());
            }

            if (newProfile.getEmail() != null) {
                existingProfile.setEmail(newProfile.getEmail());
            }

            if (newProfile.getPhone() != null) {
                existingProfile.setPhone(newProfile.getPhone());
            }
        }

        userRepository.saveAndFlush(user);

        return userMapper.entityToDto(user);
    }

    @Override
    public UserResponseDto deleteUser(String username, CredentialsDto credentialsDto) {
        User user = getActiveByUsername(username);

        verifyCredentials(user, credentialsDto);

        UserResponseDto beforeDelete = userMapper.entityToDto(user);

        user.setDeleted(true);

        if (user.getTweets() != null) {
            for (Tweet tweet : user.getTweets()) {
                tweet.setDeleted(true);
            }
        }

        userRepository.saveAndFlush(user);

        return beforeDelete;
    }

    @Override
    public UserResponseDto getUser(String username) {

        User user = getActiveByUsername(username);

        return userMapper.entityToDto(user);
    }

    @Override
    public void follow(String username, CredentialsDto credentialsDto) {

        User userToFollow = getActiveByUsername(username);
        User user = getActiveByUsername(credentialsDto.getUsername());

        verifyCredentials(user, credentialsDto);

        if (user.equals(userToFollow)) {
            throw new BadRequestException("A user cannot follow themselves.");
        }

        if (user.getFollowing().contains(userToFollow)) {
            throw new BadRequestException("You already follow this user.");
        }

        user.getFollowing().add(userToFollow);
        userToFollow.getFollowers().add(user);

        userRepository.saveAndFlush(user);
        userRepository.saveAndFlush(userToFollow);
    }

    @Override
    public Set<UserResponseDto> getFollowers(String username) {
        User user = getActiveByUsername(username);

        Set<User> activeFollowers = new HashSet<>(user.getFollowers());

        activeFollowers.removeIf(User::isDeleted);

        return userMapper.entitiesToDtos(activeFollowers);
    }

    @Override
    public List<TweetResponseDto> getFeed(String username) {
        User user = getActiveByUsername(username);
        List<Tweet> userTweets = tweetRepository.findAllByAuthorAndDeletedFalse(user);

        Set<User> activeFollowing = new HashSet<>(user.getFollowing());
        activeFollowing.removeIf(User::isDeleted);

        List<Tweet> followingTweets = tweetRepository.findAllByAuthorInAndDeletedFalse(activeFollowing);

        List<Tweet> feed = new ArrayList<>();

        feed.addAll(userTweets);
        feed.addAll(followingTweets);

        feed.sort(Comparator.comparing(Tweet::getPosted).reversed());

        return tweetMapper.entitiesToDtos(feed);
    }
}
