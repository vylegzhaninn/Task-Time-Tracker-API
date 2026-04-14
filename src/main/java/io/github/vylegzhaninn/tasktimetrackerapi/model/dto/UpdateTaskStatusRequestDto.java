package io.github.vylegzhaninn.tasktimetrackerapi.model.dto;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequestDto(
    @NotNull(message = "Новый статус задачи обязательно должен быть передан")
    TaskState state
) {}