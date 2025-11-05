package com.team_2.social_media_api.services;

import java.util.List;

import com.team_2.social_media_api.dtos.HashtagDto;
import com.team_2.social_media_api.dtos.TweetResponseDto;

public interface HashtagService {
	HashtagDto getHashtag(String label);

	HashtagDto createHashtag(String label);

	List<HashtagDto> getAllHashtags();

	List<TweetResponseDto> getTweetsByLabel(String label);
	
  boolean hashtagExists(String label);
}
