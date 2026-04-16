package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTaskRequestDto (
    @NotBlank(message = "Название задачи обязательно")
    @Size(min = 2, max = 255, message = "Название должно содержать от 2 до 255 символов")
    String title,

    @Size(max = 2000, message = "Описание не может превышать 2000 символов")
    String description,

    @NotNull(message = "Статус задачи обязателен")
    TaskStatus status
) {}