package com.team_2.social_media_api.controllers;

import com.team_2.social_media_api.dtos.CredentialsDto;
import com.team_2.social_media_api.dtos.TweetResponseDto;
import com.team_2.social_media_api.dtos.UserRequestDto;
import com.team_2.social_media_api.dtos.UserResponseDto;
import com.team_2.social_media_api.services.TweetService;
import com.team_2.social_media_api.services.UserService;
import org.springframework.web.bind.annotation.*;
import com.team_2.social_media_api.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final TweetService tweetService;
    
    @GetMapping
    public List<UserResponseDto> getAllUsers() {
        return userService.getAllUsers();
    }
  
    @GetMapping("/@{username}")
    public UserResponseDto getUser(@PathVariable String username) {
        return userService.getUser(username);
    }

    @PostMapping("/@{username}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void follow(@PathVariable String username, @RequestBody CredentialsDto credentialsDto) {
        userService.follow(username, credentialsDto);
    }

    @GetMapping("/@{username}/followers")
    public Set<UserResponseDto> getFollowers(@PathVariable String username) {
        return userService.getFollowers(username);
    }

    @GetMapping("/@{username}/feed")
    public List<TweetResponseDto> getFeed(@PathVariable String username) {
        return userService.getFeed(username);
    }
    
    @PatchMapping("/@{username}")
    public UserResponseDto updateUser(@PathVariable("username") String username, @RequestBody UserRequestDto userRequestDto) {
        return userService.updateUser(username, userRequestDto.getCredentials(), userRequestDto.getProfile());
    }
    
    @DeleteMapping("/@{username}")
    public UserResponseDto deleteUser(@PathVariable("username") String username, @RequestBody CredentialsDto credentialsDto) {
        return userService.deleteUser(username, credentialsDto);
    }
    
    @GetMapping("/@{username}/following")
    public List<UserResponseDto> getFollowing(@PathVariable("username") String username) {
        return userService.getFollowing(username);
    }
    
    @PostMapping("/@{username}/unfollow")
    public void unfollowUser(@PathVariable("username") String username, @RequestBody CredentialsDto credentialsDto) {
        userService.unfollowUser(credentialsDto != null ? credentialsDto : null, username);
    }
    
    @GetMapping("/@{username}/tweets")
    public List<TweetResponseDto> getUserTweets(@PathVariable("username") String username) {
        return tweetService.getUserTweets(username);
    }
    
    @GetMapping("/@{username}/mentions")
    public List<TweetResponseDto> getUserMentions(@PathVariable("username") String username) {
        return tweetService.getUserMentions(username);

    @PostMapping
    public UserResponseDto createUser(@RequestBody UserRequestDto userRequestDto) {
        return userService.createUser(userRequestDto);
    }

    @PatchMapping("/@{username}")
    public UserResponseDto updateProfile(@PathVariable String username, @RequestBody UserRequestDto userRequestDto) {
        return userService.updateProfile(username, userRequestDto);
    }

    @DeleteMapping("/@{username}")
    public UserResponseDto deleteUser(@PathVariable String username, @RequestBody CredentialsDto credentialsDto) {
        return userService.deleteUser(username, credentialsDto);
    }
}
