package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response;

public record RegisterResponseDto(
    Long id,
    String username,
    String token
) {}

