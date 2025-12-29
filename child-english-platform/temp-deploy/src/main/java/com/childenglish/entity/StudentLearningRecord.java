package com.childenglish.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生学习记录实体类
 */
public class StudentLearningRecord {
    private Long id;
    private Long studentId;
    private LocalDate studyDate;
    private String moduleType; // listening, reading, game
    private Integer studyTimeMinutes;
    private Integer completedCount;
    private Integer progressPercent; // 0-100
    private String progressDetail; // JSON detail
    private Integer starsEarned;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public StudentLearningRecord() {
    }

    public StudentLearningRecord(Long studentId, LocalDate studyDate, String moduleType, 
                                 Integer studyTimeMinutes, Integer completedCount, Integer starsEarned,
                                 Integer progressPercent, String progressDetail) {
        this.studentId = studentId;
        this.studyDate = studyDate;
        this.moduleType = moduleType;
        this.studyTimeMinutes = studyTimeMinutes;
        this.completedCount = completedCount;
        this.progressPercent = progressPercent;
        this.progressDetail = progressDetail;
        this.starsEarned = starsEarned;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public LocalDate getStudyDate() {
        return studyDate;
    }

    public void setStudyDate(LocalDate studyDate) {
        this.studyDate = studyDate;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    public Integer getStudyTimeMinutes() {
        return studyTimeMinutes;
    }

    public void setStudyTimeMinutes(Integer studyTimeMinutes) {
        this.studyTimeMinutes = studyTimeMinutes;
    }

    public Integer getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(Integer completedCount) {
        this.completedCount = completedCount;
    }

    public Integer getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(Integer progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getProgressDetail() {
        return progressDetail;
    }

    public void setProgressDetail(String progressDetail) {
        this.progressDetail = progressDetail;
    }

    public Integer getStarsEarned() {
        return starsEarned;
    }

    public void setStarsEarned(Integer starsEarned) {
        this.starsEarned = starsEarned;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}

