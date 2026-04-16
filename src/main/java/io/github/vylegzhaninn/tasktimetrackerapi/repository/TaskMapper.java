package io.github.vylegzhaninn.tasktimetrackerapi.repository;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskStatus;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TaskMapper {
    @Insert("""
            INSERT INTO tasks(title, description, status)
            VALUES(#{title}, #{description}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Task task);

    @Select("""
            SELECT id, title, description, status
            FROM tasks
            WHERE id = #{id}
            """)
    @Results(id = "taskResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "status", column = "status")
    })
    Task findById(@Param("id") Long id);

    @Update("""
            UPDATE tasks
            SET status = #{status}
            WHERE id = #{taskId}
            """)
    int updateStatus(@Param("taskId") Long taskId, @Param("status") TaskStatus status);
}

