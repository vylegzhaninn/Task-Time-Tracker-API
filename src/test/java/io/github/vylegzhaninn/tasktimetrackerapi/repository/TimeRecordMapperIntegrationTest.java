package io.github.vylegzhaninn.tasktimetrackerapi.repository;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.support.PostgresContainerTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TimeRecordMapperIntegrationTest extends PostgresContainerTestBase {

    @Autowired
    private TimeRecordMapper timeRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE time_records RESTART IDENTITY CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE tasks RESTART IDENTITY CASCADE");
    }

    @Test
    void shouldInsertTimeRecordAndGenerateId() {
        Long taskId = createTask("Task for insert");

        TimeRecord record = TimeRecord.builder()
            .employeeId(7L)
            .taskId(taskId)
            .startTime(LocalDateTime.parse("2026-04-10T10:00:00"))
            .endTime(LocalDateTime.parse("2026-04-10T12:00:00"))
            .workDescription("Implementation")
            .build();

        int insertedRows = timeRecordMapper.insert(record);

        assertThat(insertedRows).isEqualTo(1);
        assertThat(record.getId()).isNotNull();
    }

    @Test
    void shouldFindByEmployeeAndPeriodWithSortingAndFilters() {
        Long task1 = createTask("Task 1");
        Long task2 = createTask("Task 2");
        Long task3 = createTask("Task 3");

        timeRecordMapper.insert(TimeRecord.builder()
            .employeeId(7L)
            .taskId(task2)
            .startTime(LocalDateTime.parse("2026-04-10T11:00:00"))
            .endTime(LocalDateTime.parse("2026-04-10T12:00:00"))
            .workDescription("Second")
            .build());

        timeRecordMapper.insert(TimeRecord.builder()
            .employeeId(7L)
            .taskId(task1)
            .startTime(LocalDateTime.parse("2026-04-10T09:00:00"))
            .endTime(LocalDateTime.parse("2026-04-10T10:00:00"))
            .workDescription("First")
            .build());

        // Другой сотрудник должен быть исключен фильтром employee_id.
        timeRecordMapper.insert(TimeRecord.builder()
            .employeeId(8L)
            .taskId(task3)
            .startTime(LocalDateTime.parse("2026-04-10T09:30:00"))
            .endTime(LocalDateTime.parse("2026-04-10T10:30:00"))
            .workDescription("Other employee")
            .build());

        // Вне периода (end_time > to) должен быть исключен фильтром end_time <= to.
        timeRecordMapper.insert(TimeRecord.builder()
            .employeeId(7L)
            .taskId(task3)
            .startTime(LocalDateTime.parse("2026-04-10T12:00:00"))
            .endTime(LocalDateTime.parse("2026-04-10T13:30:00"))
            .workDescription("Out of period")
            .build());

        LocalDateTime from = LocalDateTime.parse("2026-04-10T08:00:00");
        LocalDateTime to = LocalDateTime.parse("2026-04-10T13:00:00");

        List<TimeRecord> records = timeRecordMapper.findByEmployeeAndPeriod(7L, from, to);

        assertThat(records).hasSize(2);
        assertThat(records.get(0).getTaskId()).isEqualTo(task1);
        assertThat(records.get(1).getTaskId()).isEqualTo(task2);
        assertThat(records.get(0).getStartTime()).isBefore(records.get(1).getStartTime());
    }

    private Long createTask(String title) {
        return jdbcTemplate.queryForObject(
            "INSERT INTO tasks(title, description, state) VALUES (?, ?, ?) RETURNING id",
            Long.class,
            title,
            "desc",
            "NEW"
        );
    }
}

