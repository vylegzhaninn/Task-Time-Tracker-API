package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TimeRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimeRecordServiceTest {

    @Mock
    private TimeRecordMapper timeRecordMapper;

    @Mock
    private TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    @InjectMocks
    private TimeRecordService timeRecordService;

    @Test
    void shouldCreateTimeRecord() {
        CreateTimeRecordRequestDto request = new CreateTimeRecordRequestDto(
            7L,
            3L,
            LocalDateTime.parse("2026-04-15T10:00:00"),
            LocalDateTime.parse("2026-04-15T12:00:00"),
            "Bugfix"
        );
        TimeRecord mapped = TimeRecord.builder()
            .employeeId(7L)
            .taskId(3L)
            .startTime(LocalDateTime.parse("2026-04-15T10:00:00"))
            .endTime(LocalDateTime.parse("2026-04-15T12:00:00"))
            .workDescription("Bugfix")
            .build();
        when(taskTimeTrackingDtoMapper.toTimeRecord(request)).thenReturn(mapped);

        TimeRecord created = timeRecordService.createTimeRecord(request);

        ArgumentCaptor<TimeRecord> captor = ArgumentCaptor.forClass(TimeRecord.class);
        verify(timeRecordMapper).insert(captor.capture());

        TimeRecord inserted = captor.getValue();
        assertThat(inserted.getEmployeeId()).isEqualTo(7L);
        assertThat(inserted.getTaskId()).isEqualTo(3L);
        assertThat(inserted.getStartTime()).isEqualTo(LocalDateTime.parse("2026-04-15T10:00:00"));
        assertThat(inserted.getEndTime()).isEqualTo(LocalDateTime.parse("2026-04-15T12:00:00"));
        assertThat(inserted.getWorkDescription()).isEqualTo("Bugfix");

        assertThat(created.getTaskId()).isEqualTo(3L);
    }

    @Test
    void shouldReturnRecordsForPeriod() {
        LocalDateTime from = LocalDateTime.parse("2026-04-15T00:00:00");
        LocalDateTime to = LocalDateTime.parse("2026-04-16T00:00:00");
        List<TimeRecord> expected = List.of(TimeRecord.builder().id(1L).employeeId(7L).taskId(11L).build());

        when(timeRecordMapper.findByEmployeeAndPeriod(7L, from, to)).thenReturn(expected);

        List<TimeRecord> actual = timeRecordService.getEmployeeTimeRecords(7L, from, to);

        assertThat(actual).hasSize(1);
        assertThat(actual.getFirst().getTaskId()).isEqualTo(11L);
        verify(timeRecordMapper).findByEmployeeAndPeriod(7L, from, to);
    }

    @Test
    void shouldThrowBadRequestWhenToBeforeFrom() {
        LocalDateTime from = LocalDateTime.parse("2026-04-16T00:00:00");
        LocalDateTime to = LocalDateTime.parse("2026-04-15T00:00:00");

        assertThatThrownBy(() -> timeRecordService.getEmployeeTimeRecords(7L, from, to))
            .isInstanceOf(ResponseStatusException.class)
            .satisfies(ex -> {
                ResponseStatusException rse = (ResponseStatusException) ex;
                assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.BAD_REQUEST.value());
                assertThat(rse.getReason()).isEqualTo("Parameter 'to' must be after 'from'");
            });

        verify(timeRecordMapper, never()).findByEmployeeAndPeriod(7L, from, to);
    }

    @Test
    void shouldAllowEqualPeriodBounds() {
        LocalDateTime from = LocalDateTime.parse("2026-04-15T10:00:00");
        LocalDateTime to = LocalDateTime.parse("2026-04-15T10:00:00");
        when(timeRecordMapper.findByEmployeeAndPeriod(7L, from, to)).thenReturn(List.of());

        List<TimeRecord> result = timeRecordService.getEmployeeTimeRecords(7L, from, to);

        assertThat(result).isEmpty();
        verify(timeRecordMapper).findByEmployeeAndPeriod(7L, from, to);
    }
}

