package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.TimeRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class TimeRecordService {

    private final TimeRecordMapper timeRecordMapper;

    public TimeRecord createTimeRecord(TimeRecord timeRecord) {
        log.info(
            "Creating time record employeeId={} taskId={} start={} end={}",
            timeRecord.getEmployeeId(),
            timeRecord.getTaskId(),
            timeRecord.getStartTime(),
            timeRecord.getEndTime()
        );
        if (timeRecord.getEndTime().isBefore(timeRecord.getStartTime())) {
            log.warn("Time record validation failed: endTime before startTime for employeeId={}", timeRecord.getEmployeeId());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'endTime' must be after 'startTime'");
        }
        timeRecordMapper.insert(timeRecord);
        log.info("Time record created with id={}", timeRecord.getId());
        return timeRecord;
    }

    public List<TimeRecord> getEmployeeTimeRecords(Long employeeId, LocalDateTime from, LocalDateTime to) {
        log.debug("Fetching time records employeeId={} from={} to={}", employeeId, from, to);
        if (to.isBefore(from)) {
            log.warn("Time range validation failed for employeeId={}: to={} before from={}", employeeId, to, from);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'to' must be after 'from'");
        }

        return timeRecordMapper.findByEmployeeAndPeriod(employeeId, from, to);
    }
}
