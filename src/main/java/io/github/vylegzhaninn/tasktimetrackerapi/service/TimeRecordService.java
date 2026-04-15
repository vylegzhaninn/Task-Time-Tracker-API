package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TimeRecordMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TimeRecordService {

    private final TimeRecordMapper timeRecordMapper;

    public TimeRecordService(TimeRecordMapper timeRecordMapper) {
        this.timeRecordMapper = timeRecordMapper;
    }

    public TimeRecord createTimeRecord(CreateTimeRecordRequestDto timeRecord) {
        TimeRecord createdTimeRecord = TimeRecord.builder()
            .employeeId(timeRecord.employeeId())
            .taskId(timeRecord.taskId())
            .startTime(timeRecord.startTime())
            .endTime(timeRecord.endTime())
            .workDescription(timeRecord.workDescription())
            .build();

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
