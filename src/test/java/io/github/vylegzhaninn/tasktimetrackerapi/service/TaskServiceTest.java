package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldCreateTaskAndSetGeneratedId() {
        CreateTaskRequestDto request = new CreateTaskRequestDto("New API", "Implement endpoint", TaskStatus.NEW);
        Task mappedTask = Task.builder()
            .title("New API")
            .description("Implement endpoint")
            .status(TaskStatus.NEW)
            .build();

        when(taskTimeTrackingDtoMapper.toTask(request)).thenReturn(mappedTask);

        doAnswer(invocation -> {
            Task arg = invocation.getArgument(0);
            arg.setId(42L);
            return 1;
        }).when(taskMapper).insert(any(Task.class));

        Task created = taskService.createTask(request);

        assertThat(created.getId()).isEqualTo(42L);
        assertThat(created.getTitle()).isEqualTo("New API");
        assertThat(created.getDescription()).isEqualTo("Implement endpoint");
        assertThat(created.getStatus()).isEqualTo(TaskStatus.NEW);
        verify(taskMapper).insert(any(Task.class));
    }

    @Test
    void shouldUseNewStatusWhenRequestStatusIsNull() {
        CreateTaskRequestDto request = new CreateTaskRequestDto("Task", "desc", null);
        Task mappedTask = Task.builder()
            .title("Task")
            .description("desc")
            .status(TaskStatus.NEW)
            .build();

        when(taskTimeTrackingDtoMapper.toTask(request)).thenReturn(mappedTask);

        Task created = taskService.createTask(request);

        assertThat(created.getStatus()).isEqualTo(TaskStatus.NEW);
        verify(taskMapper).insert(any(Task.class));
    }

    @Test
    void shouldThrow404WhenTaskNotFoundById() {
        when(taskMapper.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> taskService.getTaskById(999L))
            .isInstanceOf(ResponseStatusException.class)
            .satisfies(ex -> {
                ResponseStatusException rse = (ResponseStatusException) ex;
                assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.NOT_FOUND.value());
                assertThat(rse.getReason()).isEqualTo("Task not found");
            });
    }

    @Test
    void shouldReturnTaskByIdWhenExists() {
        Task existing = Task.builder()
            .id(77L)
            .title("Existing")
            .description("desc")
            .status(TaskStatus.IN_PROGRESS)
            .build();
        when(taskMapper.findById(77L)).thenReturn(existing);

        Task found = taskService.getTaskById(77L);

        assertThat(found.getId()).isEqualTo(77L);
        assertThat(found.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        verify(taskMapper).findById(77L);
    }

    @Test
    void shouldUpdateTaskStatus() {
        Task updated = Task.builder()
            .id(5L)
            .title("Task")
            .description("desc")
            .status(TaskStatus.DONE)
            .build();

        when(taskMapper.updateStatus(5L, TaskStatus.DONE)).thenReturn(1);
        when(taskMapper.findById(5L)).thenReturn(updated);

        Task result = taskService.updateTaskStatus(5L, TaskStatus.DONE);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
        verify(taskMapper).updateStatus(5L, TaskStatus.DONE);
        verify(taskMapper).findById(5L);
    }

    @Test
    void shouldThrow404WhenUpdateAffectsNoRows() {
        when(taskMapper.updateStatus(123L, TaskStatus.DONE)).thenReturn(0);

        assertThatThrownBy(() -> taskService.updateTaskStatus(123L, TaskStatus.DONE))
            .isInstanceOf(ResponseStatusException.class)
            .satisfies(ex -> {
                ResponseStatusException rse = (ResponseStatusException) ex;
                assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.NOT_FOUND.value());
                assertThat(rse.getReason()).isEqualTo("Task not found");
            });
    }
}

