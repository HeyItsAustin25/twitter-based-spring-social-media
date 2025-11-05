package com.team_2.social_media_api.mappers;

import java.util.List;
import java.util.Set;

import com.team_2.social_media_api.dtos.UserRequestDto;
import com.team_2.social_media_api.dtos.UserResponseDto;
import com.team_2.social_media_api.entities.Hashtag;
import com.team_2.social_media_api.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { CredentialsMapper.class, ProfileMapper.class})
public interface UserMapper {

    @Mapping(target = "username", source = "credentials.username")
    UserResponseDto entityToDto(User entity);
    List<UserResponseDto> entitiesToDtos(List<User> entities);

    Set<UserResponseDto> entitiesToDtos(Set<User> entities);

    User dtoToEntity(UserRequestDto userRequestDto);

}
