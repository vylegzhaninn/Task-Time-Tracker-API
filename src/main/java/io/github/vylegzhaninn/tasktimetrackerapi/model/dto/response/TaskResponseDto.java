package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;

public record TaskResponseDto(
    Long id,
    String title,
    String description,
    TaskState state
) {}

