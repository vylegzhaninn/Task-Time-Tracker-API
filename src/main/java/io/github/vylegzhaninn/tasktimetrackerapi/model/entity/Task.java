package io.github.vylegzhaninn.tasktimetrackerapi.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Alias("task")
public class Task {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
}

