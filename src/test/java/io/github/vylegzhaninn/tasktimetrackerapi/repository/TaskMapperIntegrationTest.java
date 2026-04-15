package io.github.vylegzhaninn.tasktimetrackerapi.repository;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;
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
            .state(TaskState.NEW)
            .build();

        int insertedRows = taskMapper.insert(task);

        assertThat(insertedRows).isEqualTo(1);
        assertThat(task.getId()).isNotNull();

        Task found = taskMapper.findById(task.getId());
        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Write tests");
        assertThat(found.getState()).isEqualTo(TaskState.NEW);
    }

    @Test
    void shouldUpdateTaskState() {
        Task task = Task.builder()
            .title("Finish feature")
            .description("Change state")
            .state(TaskState.NEW)
            .build();
        taskMapper.insert(task);

        int updatedRows = taskMapper.updateState(task.getId(), TaskState.DONE);

        assertThat(updatedRows).isEqualTo(1);
        Task found = taskMapper.findById(task.getId());
        assertThat(found.getState()).isEqualTo(TaskState.DONE);
    }

    @Test
    void shouldReturnNullWhenTaskNotFound() {
        Task found = taskMapper.findById(9999L);

        assertThat(found).isNull();
    }

    @Test
    void shouldReturnZeroWhenUpdateMissingTask() {
        int updatedRows = taskMapper.updateState(9999L, TaskState.DONE);

        assertThat(updatedRows).isZero();
    }
}

