package com.childenglish.mapper;

import com.childenglish.entity.StudyPlan;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface StudyPlanMapper {

    /**
     * 插入学习计划
     */
    @Insert("INSERT INTO study_plan(parent_id, child_id, plan_name, start_date, end_date, module, duration, goals, status, create_time, update_time) " +
            "VALUES (#{parentId}, #{childId}, #{planName}, #{startDate}, #{endDate}, #{module}, #{duration}, #{goals}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "planId")
    int insert(StudyPlan plan);

    /**
     * 根据ID查询学习计划
     */
    @Select("SELECT * FROM study_plan WHERE plan_id = #{planId}")
    @Results({
            @Result(property = "planId", column = "plan_id"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "childId", column = "child_id"),
            @Result(property = "planName", column = "plan_name"),
            @Result(property = "startDate", column = "start_date"),
            @Result(property = "endDate", column = "end_date"),
            @Result(property = "module", column = "module"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "goals", column = "goals"),
            @Result(property = "status", column = "status"),
            @Result(property = "completionImage", column = "completion_image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    StudyPlan findById(@Param("planId") Long planId);

    /**
     * 根据家长ID查询学习计划列表
     */
    @Select("SELECT * FROM study_plan WHERE parent_id = #{parentId} ORDER BY create_time DESC")
    @Results({
            @Result(property = "planId", column = "plan_id"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "childId", column = "child_id"),
            @Result(property = "planName", column = "plan_name"),
            @Result(property = "startDate", column = "start_date"),
            @Result(property = "endDate", column = "end_date"),
            @Result(property = "module", column = "module"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "goals", column = "goals"),
            @Result(property = "status", column = "status"),
            @Result(property = "completionImage", column = "completion_image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<StudyPlan> findByParentId(@Param("parentId") Long parentId);

    /**
     * 根据学生ID查询学习计划列表
     */
    @Select("SELECT * FROM study_plan WHERE child_id = #{childId} ORDER BY create_time DESC")
    @Results({
            @Result(property = "planId", column = "plan_id"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "childId", column = "child_id"),
            @Result(property = "planName", column = "plan_name"),
            @Result(property = "startDate", column = "start_date"),
            @Result(property = "endDate", column = "end_date"),
            @Result(property = "module", column = "module"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "goals", column = "goals"),
            @Result(property = "status", column = "status"),
            @Result(property = "completionImage", column = "completion_image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<StudyPlan> findByChildId(@Param("childId") Long childId);

    /**
     * 根据家长ID和学生ID查询学习计划列表
     */
    @Select("SELECT * FROM study_plan WHERE parent_id = #{parentId} AND child_id = #{childId} ORDER BY create_time DESC")
    @Results({
            @Result(property = "planId", column = "plan_id"),
            @Result(property = "parentId", column = "parent_id"),
            @Result(property = "childId", column = "child_id"),
            @Result(property = "planName", column = "plan_name"),
            @Result(property = "startDate", column = "start_date"),
            @Result(property = "endDate", column = "end_date"),
            @Result(property = "module", column = "module"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "goals", column = "goals"),
            @Result(property = "status", column = "status"),
            @Result(property = "completionImage", column = "completion_image"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<StudyPlan> findByParentIdAndChildId(@Param("parentId") Long parentId, @Param("childId") Long childId);

    /**
     * 更新学习计划
     */
    @Update("UPDATE study_plan SET plan_name = #{planName}, start_date = #{startDate}, end_date = #{endDate}, " +
            "module = #{module}, duration = #{duration}, goals = #{goals}, status = #{status}, completion_image = #{completionImage}, update_time = #{updateTime} WHERE plan_id = #{planId}")
    int update(StudyPlan plan);
    
    /**
     * 完成学习计划（更新状态和完成证明图片）
     */
    @Update("UPDATE study_plan SET status = '1', completion_image = #{completionImage}, update_time = #{updateTime} WHERE plan_id = #{planId}")
    int completePlan(@Param("planId") Long planId, @Param("completionImage") String completionImage, @Param("updateTime") java.time.LocalDateTime updateTime);

    /**
     * 删除学习计划
     */
    @Delete("DELETE FROM study_plan WHERE plan_id = #{planId}")
    int deleteById(@Param("planId") Long planId);
}

