package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.model.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.TaskState;
import io.github.vylegzhaninn.tasktimetrackerapi.model.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

@RestController
@RequestMapping("/api")
@Validated
public class TaskTimeTrackingController {

    private final TaskService taskService;
    private final TimeRecordService timeRecordService;

    public TaskTimeTrackingController(TaskService taskService, TimeRecordService timeRecordService) {
        this.taskService = taskService;
        this.timeRecordService = timeRecordService;
    }

    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task createdTask = taskService.createTask(Task.builder()
                .title(request.title())
                .description(request.description())
                .state(request.state() == null ? TaskState.NEW : request.state())
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @GetMapping("/tasks/{id}")
    public Task getTaskById(@PathVariable("id") Long taskId) {
        Task task = taskService.getTaskById(taskId);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return task;
    }

    @PatchMapping("/tasks/{id}/status")
    public Task updateTaskStatus(@PathVariable("id") Long taskId,
                                 @Valid @RequestBody UpdateTaskStatusRequest request) {
        boolean updated = taskService.updateTaskState(taskId, request.state());
        if (!updated) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }

        Task task = taskService.getTaskById(taskId);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return task;
    }

    @PostMapping("/time-records")
    public ResponseEntity<TimeRecord> createTimeRecord(@Valid @RequestBody CreateTimeRecordRequest request) {
        Task task = taskService.getTaskById(request.taskId());
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        if (request.endTime().isBefore(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }

        TimeRecord createdRecord = timeRecordService.createTimeRecord(TimeRecord.builder()
                .employeeId(request.employeeId())
                .taskId(request.taskId())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .workDescription(request.workDescription())
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body(createdRecord);
    }

    @GetMapping("/employees/{employeeId}/time-records")
    public List<TimeRecord> getEmployeeTimeRecords(@PathVariable Long employeeId,
                                                   @RequestParam("from")
                                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                   LocalDateTime from,
                                                   @RequestParam("to")
                                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                   LocalDateTime to) {
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'to' must be after 'from'");
        }

        return timeRecordService.getEmployeeTimeRecords(employeeId, from, to);
    }

    public record CreateTaskRequest(
            @NotBlank String title,
            String description,
            TaskState state
    ) {
    }

    public record UpdateTaskStatusRequest(
            @NotNull TaskState state
    ) {
    }

    public record CreateTimeRecordRequest(
            @NotNull Long employeeId,
            @NotNull Long taskId,
            @NotNull LocalDateTime startTime,
            @NotNull LocalDateTime endTime,
            @NotBlank String workDescription
    ) {
    }
}

