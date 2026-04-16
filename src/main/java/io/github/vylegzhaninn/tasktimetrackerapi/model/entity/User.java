package io.github.vylegzhaninn.tasktimetrackerapi.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Alias("user")
public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private LocalDateTime createdAt;
}

