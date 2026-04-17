package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TaskResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TimeRecordResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.UpdateTaskStatusRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class TaskTimeTrackingController {
    private final TaskService taskService;
    private final TimeRecordService timeRecordService;
    private final TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDto createTask(
        @Valid @RequestBody CreateTaskRequestDto request
    ) {
        Task task = taskTimeTrackingDtoMapper.toTask(request);
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.createTask(task)
        );
    }

    @GetMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponseDto getTaskById(
        @PathVariable("id") Long taskId
    ) {
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.getTaskById(taskId)
        );
    }

    @PatchMapping("/tasks/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponseDto updateTaskStatus(
        @PathVariable("id") Long taskId,
        @Valid @RequestBody UpdateTaskStatusRequestDto request
    ) {
        return taskTimeTrackingDtoMapper.toTaskResponseDto(
            taskService.updateTaskStatus(taskId, request.status())
        );
    }

    @PostMapping("/time-records")
    @ResponseStatus(HttpStatus.CREATED)
    public TimeRecordResponseDto createTimeRecord(
        @Valid @RequestBody CreateTimeRecordRequestDto request
    ) {
        TimeRecord timeRecord = taskTimeTrackingDtoMapper.toTimeRecord(request);
        return taskTimeTrackingDtoMapper.toTimeRecordResponseDto(
            timeRecordService.createTimeRecord(timeRecord)
        );
    }

    @GetMapping("/employees/{employeeId}/time-records")
    @ResponseStatus(HttpStatus.OK)
    public List<TimeRecordResponseDto> getEmployeeTimeRecords(
        @PathVariable Long employeeId,
        @RequestParam("from")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime from,
        @RequestParam("to")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime to
    ) {
        return taskTimeTrackingDtoMapper.toTimeRecordResponseDtoList(
            timeRecordService.getEmployeeTimeRecords(employeeId, from, to)
        );
    }
}

