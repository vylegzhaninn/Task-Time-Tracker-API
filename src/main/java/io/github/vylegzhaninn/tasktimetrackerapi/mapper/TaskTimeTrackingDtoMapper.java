package io.github.vylegzhaninn.tasktimetrackerapi.mapper;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTaskRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.CreateTimeRecordRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TaskResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.TimeRecordResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TimeRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskTimeTrackingDtoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", expression = "java(request.status() == null ? io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus.NEW : request.status())")
    Task toTask(CreateTaskRequestDto request);

    @Mapping(target = "id", ignore = true)
    TimeRecord toTimeRecord(CreateTimeRecordRequestDto request);

    TaskResponseDto toTaskResponseDto(Task task);

    TimeRecordResponseDto toTimeRecordResponseDto(TimeRecord timeRecord);

    List<TimeRecordResponseDto> toTimeRecordResponseDtoList(List<TimeRecord> timeRecords);
}


