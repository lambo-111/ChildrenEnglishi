package com.childenglish.mapper;

import com.childenglish.entity.TeacherRecommendation;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教师推荐和指导 Mapper
 */
@Mapper
public interface TeacherRecommendationMapper {

    /**
     * 插入推荐/指导
     */
    @Insert("INSERT INTO teacher_recommendation (teacher_id, student_id, class_id, type, content, resources, status, create_time, update_time) " +
            "VALUES (#{teacherId}, #{studentId}, #{classId}, #{type}, #{content}, #{resources}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeacherRecommendation recommendation);

    /**
     * 根据学生ID查询推荐/指导列表
     */
    @Select("SELECT * FROM teacher_recommendation WHERE student_id = #{studentId} AND status != '2' ORDER BY create_time DESC")
    List<TeacherRecommendation> findByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据教师ID查询推荐/指导列表
     */
    @Select("SELECT * FROM teacher_recommendation WHERE teacher_id = #{teacherId} AND status != '2' ORDER BY create_time DESC")
    List<TeacherRecommendation> findByTeacherId(@Param("teacherId") Long teacherId);

    /**
     * 根据类型查询推荐/指导列表
     */
    @Select("SELECT * FROM teacher_recommendation WHERE student_id = #{studentId} AND type = #{type} AND status != '2' ORDER BY create_time DESC")
    List<TeacherRecommendation> findByStudentIdAndType(@Param("studentId") Long studentId, @Param("type") String type);

    /**
     * 标记为已读
     */
    @Update("UPDATE teacher_recommendation SET status = '1', read_time = NOW(), update_time = NOW() WHERE id = #{id}")
    int markAsRead(@Param("id") Long id);

    /**
     * 删除推荐/指导（软删除）
     */
    @Update("UPDATE teacher_recommendation SET status = '2', update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询
     */
    @Select("SELECT * FROM teacher_recommendation WHERE id = #{id}")
    TeacherRecommendation findById(@Param("id") Long id);
}

