package com.team_2.social_media_api.mappers;

import com.team_2.social_media_api.dtos.ProfileDto;
import com.team_2.social_media_api.entities.Profile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    ProfileDto entityToDto(Profile entity);

    Profile dtoToEntity(ProfileDto profileDto);

}
