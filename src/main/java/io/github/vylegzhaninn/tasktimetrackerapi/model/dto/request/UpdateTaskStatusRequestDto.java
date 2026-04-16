package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequestDto(
    @NotNull(message = "Новый статус задачи обязательно должен быть передан")
    TaskStatus status
) {}