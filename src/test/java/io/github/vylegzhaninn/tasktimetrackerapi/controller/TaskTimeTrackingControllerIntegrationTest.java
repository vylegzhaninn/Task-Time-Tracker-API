package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.support.PostgresContainerTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskTimeTrackingControllerIntegrationTest extends PostgresContainerTestBase {

    private static final String TASKS_URL = "/api/tasks";
    private static final String TIME_RECORDS_URL = "/api/time-records";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JwtProvider jwtProvider;

    private String validToken;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE time_records RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE tasks RESTART IDENTITY CASCADE");

        validToken = "Bearer " + jwtProvider.generateToken("testUser");
    }

    @Test
    void shouldCreateGetAndUpdateTask() throws Exception {
        String taskBody = """
                {
                  "title": "Implement endpoint",
                  "description": "Create task controller",
                  "status": "NEW"
                }
                """;

        long taskId = createTaskAndReturnId(taskBody);

        mockMvc.perform(get("/api/tasks/{id}", taskId)
                        .header("Authorization", validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.status").value("NEW"));

        mockMvc.perform(patch("/api/tasks/{id}/status", taskId)
                        .header("Authorization", validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void shouldCreateAndFetchTimeRecordsByPeriod() throws Exception {
        long taskId = createTaskAndReturnId("""
                {
                  "title": "Task for time tracking",
                  "description": "desc",
                  "status": "NEW"
                }
                """);

        String recordBody = """
                {
                  "employeeId": 7,
                  "taskId": %d,
                  "startTime": "2026-04-10T10:00:00",
                  "endTime": "2026-04-10T12:00:00",
                  "workDescription": "Bugfix"
                }
                """.formatted(taskId);

        mockMvc.perform(post(TIME_RECORDS_URL)
                        .header("Authorization", validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(7));

        String response = mockMvc.perform(get("/api/employees/{employeeId}/time-records", 7)
                        .header("Authorization", validToken)
                        .param("from", "2026-04-10T00:00:00")
                        .param("to", "2026-04-11T00:00:00"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode records = objectMapper.readTree(response);
        assertThat(records.isArray()).isTrue();
        assertThat(records.size()).isEqualTo(1);
        assertThat(records.get(0).get("taskId").asLong()).isEqualTo(taskId);
    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/tasks/{id}", 99999L)
                        .header("Authorization", validToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found"));
    }

    @Test
    void shouldReturnBadRequestWhenPeriodIsInvalid() throws Exception {
        mockMvc.perform(get("/api/employees/{employeeId}/time-records", 7)
                        .header("Authorization", validToken)
                        .param("from", "2026-04-11T00:00:00")
                        .param("to", "2026-04-10T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter 'to' must be after 'from'"));
    }

    @Test
    void shouldReturnConflictWhenCreatingTimeRecordForNonExistentTask() throws Exception {
        String recordBody = """
                {
                  "employeeId": 7,
                  "taskId": 99999,
                  "startTime": "2026-04-10T10:00:00",
                  "endTime": "2026-04-10T12:00:00",
                  "workDescription": "Bugfix"
                }
                """;

        mockMvc.perform(post(TIME_RECORDS_URL)
                        .header("Authorization", validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Database constraint violated"));
    }

    private long createTaskAndReturnId(String taskBody) throws Exception {
        MvcResult createResult = mockMvc.perform(post(TASKS_URL)
                        .header("Authorization", validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        return created.get("id").asLong();
    }
}
