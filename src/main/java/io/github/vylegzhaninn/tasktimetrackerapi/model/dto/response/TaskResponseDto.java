package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;

public record TaskResponseDto(
    Long id,
    String title,
    String description,
    TaskStatus status
) {}

