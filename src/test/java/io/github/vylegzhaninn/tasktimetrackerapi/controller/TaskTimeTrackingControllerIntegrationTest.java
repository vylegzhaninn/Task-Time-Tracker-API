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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE time_records RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE tasks RESTART IDENTITY CASCADE");
    }

    @Test
    void shouldCreateGetAndUpdateTask() throws Exception {
        String taskBody = """
                {
                  "title": "Implement endpoint",
                  "description": "Create task controller",
                  "state": "NEW"
                }
                """;

        String createResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Implement endpoint"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode created = objectMapper.readTree(createResult);
        long taskId = created.get("id").asLong();

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.state").value("NEW"));

        mockMvc.perform(patch("/api/tasks/{id}/status", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"state\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("DONE"));
    }

    @Test
    void shouldCreateAndFetchTimeRecordsByPeriod() throws Exception {
        String createTaskResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Task for time tracking\",\"description\":\"desc\",\"state\":\"NEW\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long taskId = objectMapper.readTree(createTaskResult).get("id").asLong();

        String recordBody = """
                {
                  "employeeId": 7,
                  "taskId": %d,
                  "startTime": "2026-04-10T10:00:00",
                  "endTime": "2026-04-10T12:00:00",
                  "workDescription": "Bugfix"
                }
                """.formatted(taskId);

        mockMvc.perform(post("/api/time-records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recordBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(7));

        String response = mockMvc.perform(get("/api/employees/{employeeId}/time-records", 7)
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
}
