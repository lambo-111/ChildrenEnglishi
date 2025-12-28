package com.childenglish.mapper;

import com.childenglish.entity.StudentLearningRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 学生学习记录Mapper
 */
@Mapper
public interface StudentLearningRecordMapper {

    /**
     * 插入或更新学习记录
     */
    @Insert("INSERT INTO student_learning_record " +
            "(student_id, study_date, module_type, study_time_minutes, completed_count, progress_percent, progress_detail, stars_earned, create_time, update_time) " +
            "VALUES (#{studentId}, #{studyDate}, #{moduleType}, #{studyTimeMinutes}, #{completedCount}, #{progressPercent}, #{progressDetail}, #{starsEarned}, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE " +
            "study_time_minutes = GREATEST(study_time_minutes, VALUES(study_time_minutes)), " +
            "completed_count = GREATEST(completed_count, VALUES(completed_count)), " +
            "progress_percent = GREATEST(progress_percent, VALUES(progress_percent)), " +
            "progress_detail = IFNULL(VALUES(progress_detail), progress_detail), " +
            "stars_earned = GREATEST(stars_earned, VALUES(stars_earned)), " +
            "update_time = NOW()")
    int insertOrUpdate(StudentLearningRecord record);

    /**
     * 根据学生ID和日期范围查询学习记录
     */
    @Select("SELECT * FROM student_learning_record " +
            "WHERE student_id = #{studentId} " +
            "AND study_date >= #{startDate} AND study_date <= #{endDate} " +
            "ORDER BY study_date DESC, module_type")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "studyDate", column = "study_date"),
            @Result(property = "moduleType", column = "module_type"),
            @Result(property = "studyTimeMinutes", column = "study_time_minutes"),
            @Result(property = "completedCount", column = "completed_count"),
            @Result(property = "progressPercent", column = "progress_percent"),
            @Result(property = "progressDetail", column = "progress_detail"),
            @Result(property = "starsEarned", column = "stars_earned"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<StudentLearningRecord> findByStudentIdAndDateRange(@Param("studentId") Long studentId,
                                                             @Param("startDate") LocalDate startDate,
                                                             @Param("endDate") LocalDate endDate);

    /**
     * 根据学生ID和日期查询指定日期的学习记录
     */
    @Select("SELECT * FROM student_learning_record " +
            "WHERE student_id = #{studentId} AND study_date = #{studyDate}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "studyDate", column = "study_date"),
            @Result(property = "moduleType", column = "module_type"),
            @Result(property = "studyTimeMinutes", column = "study_time_minutes"),
            @Result(property = "completedCount", column = "completed_count"),
            @Result(property = "progressPercent", column = "progress_percent"),
            @Result(property = "progressDetail", column = "progress_detail"),
            @Result(property = "starsEarned", column = "stars_earned"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<StudentLearningRecord> findByStudentIdAndDate(@Param("studentId") Long studentId,
                                                        @Param("studyDate") LocalDate studyDate);

    /**
     * 批量查询多个学生的学习统计（按日期范围汇总）
     */
    @Select("<script>" +
            "SELECT student_id, " +
            "SUM(study_time_minutes) as study_time_minutes, " +
            "SUM(completed_count) as completed_count, " +
            "SUM(stars_earned) as stars_earned " +
            "FROM student_learning_record " +
            "WHERE student_id IN " +
            "<foreach collection=\"studentIds\" item=\"id\" open=\"(\" separator=\",\" close=\")\">" +
            "#{id}" +
            "</foreach>" +
            " AND study_date &gt;= #{startDate} AND study_date &lt;= #{endDate} " +
            "GROUP BY student_id" +
            "</script>")
    @Results({
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "studyTimeMinutes", column = "study_time_minutes"),
            @Result(property = "completedCount", column = "completed_count"),
            @Result(property = "starsEarned", column = "stars_earned")
    })
    List<StudentLearningRecord> findStatsByStudentIds(@Param("studentIds") List<Long> studentIds,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);

    /**
     * 批量查询多个学生的学习统计（按学生和模块类型分组）
     */
    @Select("<script>" +
            "SELECT student_id, module_type, " +
            "SUM(study_time_minutes) as study_time_minutes, " +
            "SUM(completed_count) as completed_count, " +
            "SUM(stars_earned) as stars_earned " +
            "FROM student_learning_record " +
            "WHERE student_id IN " +
            "<foreach collection=\"studentIds\" item=\"id\" open=\"(\" separator=\",\" close=\")\">" +
            "#{id}" +
            "</foreach>" +
            " AND study_date &gt;= #{startDate} AND study_date &lt;= #{endDate} " +
            "GROUP BY student_id, module_type" +
            "</script>")
    @Results({
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "moduleType", column = "module_type"),
            @Result(property = "studyTimeMinutes", column = "study_time_minutes"),
            @Result(property = "completedCount", column = "completed_count"),
            @Result(property = "starsEarned", column = "stars_earned")
    })
    List<StudentLearningRecord> findStatsByStudentIdsGroupByModule(@Param("studentIds") List<Long> studentIds,
                                                                    @Param("startDate") LocalDate startDate,
                                                                    @Param("endDate") LocalDate endDate);
}

