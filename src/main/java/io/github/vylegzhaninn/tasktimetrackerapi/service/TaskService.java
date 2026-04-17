package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import lombok.RequiredArgsConstructor;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TaskMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;

    public Task createTask(Task task) {
        taskMapper.insert(task);
        return task;
    }

    public Task getTaskById(Long taskId) {
        Task task = taskMapper.findById(taskId);

        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return task;
    }

    public Task updateTaskStatus(Long taskId, TaskStatus status) {
        boolean updated = taskMapper.updateStatus(taskId, status) > 0;
        if (!updated) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }

        return getTaskById(taskId);
    }
}

