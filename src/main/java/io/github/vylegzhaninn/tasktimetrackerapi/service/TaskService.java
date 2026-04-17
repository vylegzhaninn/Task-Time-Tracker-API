package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TaskMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;

    public Task createTask(Task task) {
        log.info("Creating task title={} status={}", task.getTitle(), task.getStatus());
        taskMapper.insert(task);
        log.info("Task created with id={}", task.getId());
        return task;
    }

    public Task getTaskById(Long taskId) {
        log.debug("Fetching task by id={}", taskId);
        Task task = taskMapper.findById(taskId);

        if (task == null) {
            log.warn("Task not found id={}", taskId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        log.debug("Task found id={} status={}", task.getId(), task.getStatus());
        return task;
    }

    public Task updateTaskStatus(Long taskId, TaskStatus status) {
        log.info("Updating task status id={} newStatus={}", taskId, status);
        boolean updated = taskMapper.updateStatus(taskId, status) > 0;
        if (!updated) {
            log.warn("Task status update failed: task not found id={}", taskId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }

        log.info("Task status updated id={} newStatus={}", taskId, status);
        return getTaskById(taskId);
    }
}

