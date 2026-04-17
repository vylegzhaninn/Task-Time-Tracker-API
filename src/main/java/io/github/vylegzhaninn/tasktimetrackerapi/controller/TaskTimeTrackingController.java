package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.exception.ApiErrorResponse;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TaskResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TimeRecordResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.UpdateTaskStatusRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Task Time Tracking", description = "Операции с задачами и учетом рабочего времени")
public class TaskTimeTrackingController {
    private final TaskService taskService;
    private final TimeRecordService timeRecordService;
    private final TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать задачу", description = "Создает новую задачу и возвращает созданную сущность")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Задача создана"),
        @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректное тело запроса",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public TaskResponseDto createTask(
        @Valid @RequestBody CreateTaskRequestDto request
    ) {
        log.info("HTTP POST /api/tasks title={} status={}", request.title(), request.status());
        Task task = taskTimeTrackingDtoMapper.toTask(request);
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.createTask(task)
        );
    }

    @GetMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить задачу по ID", description = "Возвращает задачу по идентификатору")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Задача найдена"),
        @ApiResponse(responseCode = "404", description = "Задача не найдена",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public TaskResponseDto getTaskById(
        @PathVariable("id") Long taskId
    ) {
        log.debug("HTTP GET /api/tasks/{}", taskId);
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.getTaskById(taskId)
        );
    }

    @PatchMapping("/tasks/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Обновить статус задачи", description = "Изменяет статус существующей задачи")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Статус обновлен"),
        @ApiResponse(responseCode = "400", description = "Ошибка валидации или некорректное тело запроса",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Задача не найдена",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public TaskResponseDto updateTaskStatus(
        @PathVariable("id") Long taskId,
        @Valid @RequestBody UpdateTaskStatusRequestDto request
    ) {
        log.info("HTTP PATCH /api/tasks/{}/status newStatus={}", taskId, request.status());
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.updateTaskStatus(taskId, request.status())
        );
    }

    @PostMapping("/time-records")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать запись времени", description = "Создает запись учета времени по задаче")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Запись времени создана"),
        @ApiResponse(responseCode = "400", description = "Ошибка валидации, некорректное тело или диапазон времени",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Нарушение ограничений базы данных",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public TimeRecordResponseDto createTimeRecord(
        @Valid @RequestBody CreateTimeRecordRequestDto request
    ) {
        log.info(
            "HTTP POST /api/time-records employeeId={} taskId={} start={} end={}",
            request.employeeId(),
            request.taskId(),
            request.startTime(),
            request.endTime()
        );
        TimeRecord timeRecord = taskTimeTrackingDtoMapper.toTimeRecord(request);
        return taskTimeTrackingDtoMapper.toTimeRecordResponseDto(
            timeRecordService.createTimeRecord(timeRecord)
        );
    }

    @GetMapping("/employees/{employeeId}/time-records")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить записи времени сотрудника", description = "Возвращает список записей сотрудника за период")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список записей получен"),
        @ApiResponse(responseCode = "400", description = "Некорректный диапазон дат",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public List<TimeRecordResponseDto> getEmployeeTimeRecords(
        @PathVariable Long employeeId,
        @RequestParam("from")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime from,
        @RequestParam("to")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime to
    ) {
        log.debug("HTTP GET /api/employees/{}/time-records from={} to={}", employeeId, from, to);
        return taskTimeTrackingDtoMapper.toTimeRecordResponseDtoList(
            timeRecordService.getEmployeeTimeRecords(employeeId, from, to)
        );
    }
}

