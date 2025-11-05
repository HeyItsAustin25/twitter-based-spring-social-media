package com.team_2.social_media_api.repositories;

import com.team_2.social_media_api.entities.User;
import com.team_2.social_media_api.mappers.UserMapper;
import com.team_2.social_media_api.entities.Hashtag;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
	  
    User findByCredentialsUsername(String username);

    Optional<User> findByCredentials_Username(String username);

}
