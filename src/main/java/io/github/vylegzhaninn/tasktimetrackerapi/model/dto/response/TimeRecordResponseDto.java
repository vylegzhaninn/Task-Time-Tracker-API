package io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response;

import java.time.LocalDateTime;

public record TimeRecordResponseDto(
    Long id,
    Long employeeId,
    Long taskId,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String workDescription
) {}

