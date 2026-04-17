package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response;

public record AuthResponseDto(
    Long id,
    String username,
    String token
) {}

