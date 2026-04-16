package io.github.vylegzhaninn.tasktimetrackerapi.model.dto;

public record RegisterResponseDto(
    Long id,
    String username,
    String token
) {}

