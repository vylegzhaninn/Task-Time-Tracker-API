package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TimeRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TimeRecordService {

    private final TimeRecordMapper timeRecordMapper;

    public TimeRecordService(TimeRecordMapper timeRecordMapper) {
        this.timeRecordMapper = timeRecordMapper;
    }

    public TimeRecord createTimeRecord(TimeRecord timeRecord) {
        timeRecordMapper.insert(timeRecord);
        return timeRecord;
    }

    public List<TimeRecord> getEmployeeTimeRecords(Long employeeId, LocalDateTime from, LocalDateTime to) {
        return timeRecordMapper.findByEmployeeAndPeriod(employeeId, from, to);
    }
}

