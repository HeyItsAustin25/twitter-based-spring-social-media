package com.team_2.social_media_api.mappers;

import java.util.List;

import com.team_2.social_media_api.dtos.TweetRequestDto;
import com.team_2.social_media_api.dtos.TweetResponseDto;
import com.team_2.social_media_api.entities.Tweet;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { UserMapper.class})
public interface TweetMapper {

    TweetResponseDto entityToDto(Tweet entity);

    List<TweetResponseDto> entitiesToDtos(List<Tweet> entities);

    Tweet dtoToEntity(TweetRequestDto tweetRequestDto);

}
