package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.TaskTimeTrackingDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TimeRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TimeRecordService {

    private final TimeRecordMapper timeRecordMapper;
    private final TaskTimeTrackingDtoMapper taskTimeTrackingDtoMapper;

    public TimeRecord createTimeRecord(CreateTimeRecordRequestDto timeRecord) {
        TimeRecord createdTimeRecord = taskTimeTrackingDtoMapper.toTimeRecord(timeRecord);

        timeRecordMapper.insert(createdTimeRecord);
        return createdTimeRecord;
    }

    public List<TimeRecord> getEmployeeTimeRecords(Long employeeId, LocalDateTime from, LocalDateTime to) {
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'to' must be after 'from'");
        }

        return timeRecordMapper.findByEmployeeAndPeriod(employeeId, from, to);
    }
}
