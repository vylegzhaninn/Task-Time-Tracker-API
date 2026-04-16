package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TaskResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TimeRecordResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TaskService;
import io.github.vylegzhaninn.tasktimetrackerapi.service.TimeRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import java.time.LocalDateTime;
import java.util.List;

import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtAuthenticationFilter;
import io.github.vylegzhaninn.tasktimetrackerapi.security.SecurityConfig;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskTimeTrackingController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class TaskTimeTrackingControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private TimeRecordService timeRecordService;

    @MockitoBean
    private TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    @MockitoBean
    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        when(jwtProvider.validateToken("test-token")).thenReturn(true);
        when(jwtProvider.getUsernameFromToken("test-token")).thenReturn("testUser");
    }

    @Test
    void shouldReturnNotFoundErrorBodyWhenTaskMissing() throws Exception {
        when(taskService.getTaskById(42L))
            .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        mockMvc.perform(get("/api/tasks/{id}", 42L)
                        .header("Authorization", "Bearer test-token"))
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

        mockMvc.perform(get("/api/tasks/{id}", 43L)
                        .header("Authorization", "Bearer test-token"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Not Found"));
    }

    @Test
    void shouldReturnValidationErrorWhenCreateTaskPayloadInvalid() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": " ",
                          "description": "desc",
                          "status": "NEW"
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
                        .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Task\",\"description\":\"desc\",\"status\":\"UNKNOWN\"}"))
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
            .status(TaskStatus.NEW)
            .build();

        when(taskService.createTask(any())).thenReturn(createdTask);
        when(taskTimeTrackingDtoMapper.toTaskResponseDto(createdTask))
            .thenReturn(new TaskResponseDto(10L, "Task", "desc", TaskStatus.NEW));

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Task",
                                  "description": "desc",
                                  "status": "NEW"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Task"));
    }

    @Test
    void shouldCreateTimeRecord() throws Exception {
        String reqBody = """
                {
                  "taskId": 1,
                  "employeeId": 1,
                  "startTime": "2026-04-10T10:00:00",
                  "endTime": "2026-04-10T12:00:00",
                  "workDescription": "Bugfix"
                }
                """;

        TimeRecord resp = TimeRecord.builder()
                .id(10L)
                .taskId(1L)
                .employeeId(1L)
                .startTime(LocalDateTime.parse("2026-04-10T10:00:00"))
                .endTime(LocalDateTime.parse("2026-04-10T12:00:00"))
                .workDescription("Bugfix")
                .build();

        when(timeRecordService.createTimeRecord(any())).thenReturn(resp);
        when(taskTimeTrackingDtoMapper.toTimeRecordResponseDto(resp))
            .thenReturn(new TimeRecordResponseDto(
                10L,
                1L,
                1L,
                LocalDateTime.parse("2026-04-10T10:00:00"),
                LocalDateTime.parse("2026-04-10T12:00:00"),
                "Bugfix"
            ));

        mockMvc.perform(post("/api/time-records")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void shouldGetTaskById() throws Exception {
        Task resp = Task.builder()
                .id(1L)
                .title("Task")
                .description("desc")
                .status(TaskStatus.NEW)
                .build();

        when(taskService.getTaskById(1L)).thenReturn(resp);
        when(taskTimeTrackingDtoMapper.toTaskResponseDto(resp))
            .thenReturn(new TaskResponseDto(1L, "Task", "desc", TaskStatus.NEW));

        mockMvc.perform(get("/api/tasks/1")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldUpdateTaskStatus() throws Exception {
        Task resp = Task.builder()
                .id(1L)
                .title("Task")
                .description("desc")
                .status(TaskStatus.DONE)
                .build();

        when(taskService.updateTaskStatus(anyLong(), any())).thenReturn(resp);
        when(taskTimeTrackingDtoMapper.toTaskResponseDto(resp))
            .thenReturn(new TaskResponseDto(1L, "Task", "desc", TaskStatus.DONE));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void shouldGetTimeRecords() throws Exception {
        TimeRecord resp = TimeRecord.builder()
                .id(10L)
                .taskId(1L)
                .employeeId(1L)
                .startTime(LocalDateTime.parse("2026-04-10T10:00:00"))
                .endTime(LocalDateTime.parse("2026-04-10T12:00:00"))
                .workDescription("Bugfix")
                .build();

        when(timeRecordService.getEmployeeTimeRecords(eq(1L), any(), any()))
                .thenReturn(List.of(resp));
        when(taskTimeTrackingDtoMapper.toTimeRecordResponseDtoList(List.of(resp)))
            .thenReturn(List.of(new TimeRecordResponseDto(
                10L,
                1L,
                1L,
                LocalDateTime.parse("2026-04-10T10:00:00"),
                LocalDateTime.parse("2026-04-10T12:00:00"),
                "Bugfix"
            )));

        mockMvc.perform(get("/api/employees/1/time-records")
                        .header("Authorization", "Bearer test-token")
                        .param("from", "2026-04-10T10:00:00")
                        .param("to", "2026-04-10T12:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }
}
