package io.github.vylegzhaninn.tasktimetrackerapi.mapper;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.RegisterResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthDtoMapper {

    @Mapping(target = "token", source = "token")
    RegisterResponseDto toRegisterResponseDto(User user, String token);
}

