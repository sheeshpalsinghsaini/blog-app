package com.intelligence.learning.mapper;

import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.model.dto.UserDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // mapping UserEntity to UserDto
    UserDto toDTO(UserEntity userEntity);
    // mapping UserDto to UserEntity
    UserEntity toEntity(UserDto userDto);
}
