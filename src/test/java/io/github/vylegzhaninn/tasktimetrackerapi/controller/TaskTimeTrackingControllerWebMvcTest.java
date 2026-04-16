package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.exception.GlobalExceptionHandler;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskTimeTrackingController.class)
@Import(GlobalExceptionHandler.class)
class TaskTimeTrackingControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @MockBean
    private TimeRecordService timeRecordService;

    @Test
    void shouldReturnNotFoundErrorBodyWhenTaskMissing() throws Exception {
        when(taskService.getTaskById(42L))
            .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        mockMvc.perform(get("/api/tasks/{id}", 42L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("Task not found"))
            .andExpect(jsonPath("$.path").value("/api/tasks/42"))
            .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void shouldUseReasonPhraseWhenResponseStatusReasonMissing() throws Exception {
        when(taskService.getTaskById(43L))
            .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/tasks/{id}", 43L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Not Found"));
    }

    @Test
    void shouldReturnValidationErrorWhenCreateTaskPayloadInvalid() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": " ",
                          "description": "desc",
                          "state": "NEW"
                        }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.details").isArray())
            .andExpect(jsonPath("$.details[0]").exists());
    }

    @Test
    void shouldReturnBadRequestWhenBodyMalformed() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Task\",\"description\":\"desc\",\"state\":\"UNKNOWN\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Malformed request body"))
            .andExpect(jsonPath("$.details").isArray())
            .andExpect(jsonPath("$.details[0]").exists());
    }

    @Test
    void shouldCreateTaskWhenPayloadValid() throws Exception {
        Task createdTask = Task.builder()
            .id(10L)
            .title("Task")
            .description("desc")
            .state(TaskState.NEW)
            .build();

        when(taskService.createTask(any())).thenReturn(createdTask);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "Task",
                          "description": "desc",
                          "state": "NEW"
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.title").value("Task"));
    }

    @Test
    void shouldReturnBadRequestWhenServiceRejectsPeriodBounds() throws Exception {
        when(timeRecordService.getEmployeeTimeRecords(eq(7L), any(), any()))
            .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'to' must be after 'from'"));

        mockMvc.perform(get("/api/employees/{employeeId}/time-records", 7)
                .param("from", "2026-04-11T00:00:00")
                .param("to", "2026-04-10T00:00:00"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Parameter 'to' must be after 'from'"));
    }

    @Test
    void shouldReturnInternalServerErrorWhenUnexpectedExceptionThrown() throws Exception {
        when(taskService.getTaskById(99L)).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/api/tasks/{id}", 99L))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status").value(500))
            .andExpect(jsonPath("$.message").value("Unexpected server error"))
            .andExpect(jsonPath("$.details[0]").value("IllegalStateException"));
    }
}


