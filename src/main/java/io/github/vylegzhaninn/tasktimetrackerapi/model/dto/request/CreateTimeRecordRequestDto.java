package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateTimeRecordRequestDto(
    @NotNull(message = "ID сотрудника не указан")
    @Positive(message = "ID сотрудника должен быть положительным числом")
    Long employeeId,

    @NotNull(message = "ID задачи не указан")
    @Positive(message = "ID задачи должен быть положительным числом")
    Long taskId,

    @NotNull(message = "Время начала не указано")
    LocalDateTime startTime,

    @NotNull(message = "Время окончания не указано")
    LocalDateTime endTime,

    @NotBlank(message = "Описание работы обязательно")
    @Size(max = 2000, message = "Описание не может превышать 2000 символов")
    String workDescription
) {}