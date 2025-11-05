package com.team_2.social_media_api.repositories;

import com.team_2.social_media_api.entities.Tweet;
import com.team_2.social_media_api.entities.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {
	  List<Tweet> findAllByAuthorOrderByPostedDesc(User author);

	  List<Tweet> findAllByInReplyToOrderByPostedDesc(Tweet tweet);

	  List<Tweet> findAllByRepostOfOrderByPostedDesc(Tweet tweet);
  
    List<Tweet> findAllByAuthorAndDeletedFalse(User author);

    List<Tweet> findAllByAuthorInAndDeletedFalse(Collection<User> following);

    Optional<Tweet> findByIdAndDeletedFalse(Long id);

    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();

    List<Tweet> findAllByInReplyToAndDeletedFalse(Tweet tweet);
}
