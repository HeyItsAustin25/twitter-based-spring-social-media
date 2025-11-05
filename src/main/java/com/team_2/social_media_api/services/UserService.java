package com.team_2.social_media_api.services;

import java.util.List;
import java.util.Set;

import com.team_2.social_media_api.dtos.ProfileDto;
import com.team_2.social_media_api.dtos.CredentialsDto;
import com.team_2.social_media_api.dtos.TweetResponseDto;
import com.team_2.social_media_api.dtos.UserRequestDto;
import com.team_2.social_media_api.dtos.UserResponseDto;

public interface UserService {
	List<UserResponseDto> getAllUsers();

	UserResponseDto createUser(CredentialsDto credentialsDto, ProfileDto profileDto);

	UserResponseDto getUserByUsername(String username);

	void followUser(CredentialsDto credentials, String usernameToFollow);

	void unfollowUser(CredentialsDto credentials, String usernameToUnfollow);

	List<UserResponseDto> getFollowers(String username);

	List<UserResponseDto> getFollowing(String username);

	UserResponseDto deleteUser(String username, CredentialsDto credentials);

	UserResponseDto updateUser(String username, CredentialsDto credentials, ProfileDto profileDto);

  //create helper method to do the same thing as validate methods

  UserResponseDto createUser(UserRequestDto userRequestDto);

  UserResponseDto updateProfile(String username, UserRequestDto userRequestDto);

  UserResponseDto deleteUser(String username, CredentialsDto credentialsDto);

  UserResponseDto getUser(String username);

  void follow(String username, CredentialsDto credentialsDto);

  Set<UserResponseDto> getFollowers(String username);

  List<TweetResponseDto> getFeed(String username);


}
