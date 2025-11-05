package com.team_2.social_media_api.mappers;

import com.team_2.social_media_api.dtos.HashtagDto;
import com.team_2.social_media_api.entities.Hashtag;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HashtagMapper {

    HashtagDto entityToDto(Hashtag entity);

    List<HashtagDto> entitiesToDtos(List<Hashtag> entities);

    Hashtag dtoToEntity(HashtagDto hashtagDto);

}
