package io.github.vylegzhaninn.tasktimetrackerapi.mapper;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.AuthResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthDtoMapper {
    AuthResponseDto toRegisterResponseDto(User user, String token);
}

