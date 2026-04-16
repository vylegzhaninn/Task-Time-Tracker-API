package io.github.vylegzhaninn.tasktimetrackerapi.repository;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import io.github.vylegzhaninn.tasktimetrackerapi.support.PostgresContainerTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TaskMapperIntegrationTest extends PostgresContainerTestBase {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE time_records RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE tasks RESTART IDENTITY CASCADE");
    }

    @Test
    void shouldInsertAndFindTaskById() {
        Task task = Task.builder()
            .title("Write tests")
            .description("DAO integration")
            .status(TaskStatus.NEW)
            .build();

        int insertedRows = taskMapper.insert(task);

        assertThat(insertedRows).isEqualTo(1);
        assertThat(task.getId()).isNotNull();

        Task found = taskMapper.findById(task.getId());
        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Write tests");
        assertThat(found.getStatus()).isEqualTo(TaskStatus.NEW);
    }

    @Test
    void shouldUpdateTaskStatus() {
        Task task = Task.builder()
            .title("Finish feature")
            .description("Change status")
            .status(TaskStatus.NEW)
            .build();
        taskMapper.insert(task);

        int updatedRows = taskMapper.updateStatus(task.getId(), TaskStatus.DONE);

        assertThat(updatedRows).isEqualTo(1);
        Task found = taskMapper.findById(task.getId());
        assertThat(found.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void shouldReturnNullWhenTaskNotFound() {
        Task found = taskMapper.findById(9999L);

        assertThat(found).isNull();
    }

    @Test
    void shouldReturnZeroWhenUpdateMissingTask() {
        int updatedRows = taskMapper.updateStatus(9999L, TaskStatus.DONE);

        assertThat(updatedRows).isZero();
    }
}

