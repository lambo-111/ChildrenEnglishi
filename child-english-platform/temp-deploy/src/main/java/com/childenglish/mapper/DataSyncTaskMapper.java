package com.childenglish.mapper;

import com.childenglish.entity.DataSyncTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataSyncTaskMapper {

    @Insert("INSERT INTO data_sync_task (task_name, source_table, target_table, sync_type, sync_status, start_time) " +
            "VALUES (#{taskName}, #{sourceTable}, #{targetTable}, #{syncType}, #{syncStatus}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "taskId")
    int insert(DataSyncTask task);

    @Select("SELECT * FROM data_sync_task WHERE task_id = #{taskId}")
    @Results({
            @Result(property = "taskId", column = "task_id"),
            @Result(property = "taskName", column = "task_name"),
            @Result(property = "sourceTable", column = "source_table"),
            @Result(property = "targetTable", column = "target_table"),
            @Result(property = "syncType", column = "sync_type"),
            @Result(property = "syncStatus", column = "sync_status"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "endTime", column = "end_time"),
            @Result(property = "syncCount", column = "sync_count"),
            @Result(property = "errorMessage", column = "error_message")
    })
    DataSyncTask findById(@Param("taskId") Long taskId);

    @Select("SELECT * FROM data_sync_task WHERE source_table = #{sourceTable} ORDER BY start_time DESC LIMIT #{limit}")
    List<DataSyncTask> findBySourceTable(@Param("sourceTable") String sourceTable, @Param("limit") int limit);

    @Update("UPDATE data_sync_task SET sync_status = #{syncStatus}, sync_count = #{syncCount}, " +
            "end_time = NOW(), update_time = NOW() WHERE task_id = #{taskId}")
    int updateStatus(@Param("taskId") Long taskId, @Param("syncStatus") String syncStatus, 
                     @Param("syncCount") Long syncCount);
}

