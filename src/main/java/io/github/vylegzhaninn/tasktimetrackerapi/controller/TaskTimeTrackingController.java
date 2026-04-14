package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.UpdateTaskStatusRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskTimeTrackingController {
    private final TaskService taskService;
    private final TimeRecordService timeRecordService;

    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    @GetMapping("/tasks/{id}")
    public Task getTaskById(@PathVariable("id") Long taskId) {
        return taskService.getTaskById(taskId);
    }

    @PatchMapping("/tasks/{id}/status")
    public Task updateTaskStatus(
        @PathVariable("id") Long taskId,
        @Valid @RequestBody UpdateTaskStatusRequestDto request
    ) {
        return taskService.updateTaskState(taskId, request.state());
    }

    @PostMapping("/time-records")
    public ResponseEntity<TimeRecord> createTimeRecord(
        @Valid @RequestBody CreateTimeRecordRequestDto request
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(timeRecordService.createTimeRecord(request));
    }

    @GetMapping("/employees/{employeeId}/time-records")
    public List<TimeRecord> getEmployeeTimeRecords(
        @PathVariable Long employeeId,
        @RequestParam("from")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime from,
        @RequestParam("to")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime to
    ) {
        return timeRecordService.getEmployeeTimeRecords(employeeId, from, to);
    }
}

