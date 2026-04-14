package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.TaskState;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TaskMapper;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public Task createTask(Task task) {
        taskMapper.insert(task);
        return task;
    }

    public Task getTaskById(Long taskId) {
        return taskMapper.findById(taskId);
    }

    public boolean updateTaskState(Long taskId, TaskState state) {
        return taskMapper.updateState(taskId, state) > 0;
    }
}

