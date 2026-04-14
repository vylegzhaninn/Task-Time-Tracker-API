package io.github.vylegzhaninn.tasktimetrackerapi.repository;

import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.Task;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.TaskState;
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
            INSERT INTO tasks(title, description, state)
            VALUES(#{title}, #{description}, #{state})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Task task);

    @Select("""
            SELECT id, title, description, state
            FROM tasks
            WHERE id = #{id}
            """)
    @Results(id = "taskResultMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "state", column = "state")
    })
    Task findById(@Param("id") Long id);

    @Update("""
            UPDATE tasks
            SET state = #{state}
            WHERE id = #{taskId}
            """)
    int updateState(@Param("taskId") Long taskId, @Param("state") TaskState state);
}

