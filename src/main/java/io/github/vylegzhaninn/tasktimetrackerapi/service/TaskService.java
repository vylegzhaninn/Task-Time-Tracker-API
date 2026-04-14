package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TaskMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public Task createTask(CreateTaskRequestDto request) {
        Task createdTask = Task.builder()
            .title(request.title())
            .description(request.description())
            .state(request.state() == null ? TaskState.NEW : request.state())
            .build();
        taskMapper.insert(createdTask);
        return createdTask;
    }

    public Task getTaskById(Long taskId) {
        Task task = taskMapper.findById(taskId);

        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        return task;
    }

    public Task updateTaskState(Long taskId, TaskState state) {
        boolean updated = taskMapper.updateState(taskId, state) > 0;
        if (!updated) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }

        return getTaskById(taskId);
    }
}

