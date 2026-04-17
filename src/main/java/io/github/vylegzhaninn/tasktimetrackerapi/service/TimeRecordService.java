package io.github.vylegzhaninn.tasktimetrackerapi.service;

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

    public TimeRecord createTimeRecord(TimeRecord timeRecord) {
        if (timeRecord.getEndTime().isBefore(timeRecord.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'endTime' must be after 'startTime'");
        }
        timeRecordMapper.insert(timeRecord);
        return timeRecord;
    }

    public List<TimeRecord> getEmployeeTimeRecords(Long employeeId, LocalDateTime from, LocalDateTime to) {
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'to' must be after 'from'");
        }

        return timeRecordMapper.findByEmployeeAndPeriod(employeeId, from, to);
    }
}
