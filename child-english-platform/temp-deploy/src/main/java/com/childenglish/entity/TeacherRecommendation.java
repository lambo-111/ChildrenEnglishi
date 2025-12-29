package com.childenglish.entity;

import java.time.LocalDateTime;

/**
 * 教师推荐和指导实体类
 */
public class TeacherRecommendation {
    private Long id;
    private Long teacherId;
    private Long studentId;
    private Long classId;
    private String type;  // recommendation=每日推荐, guidance=个性化指导
    private String content;  // 推荐/指导内容（HTML格式）
    private String resources;  // 关联资源（JSON格式）
    private String status;  // 0=已发送, 1=已读, 2=已删除
    private LocalDateTime readTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public TeacherRecommendation() {
    }

    public TeacherRecommendation(Long teacherId, Long studentId, String type, String content) {
        this.teacherId = teacherId;
        this.studentId = studentId;
        this.type = type;
        this.content = content;
        this.status = "0";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getResources() {
        return resources;
    }

    public void setResources(String resources) {
        this.resources = resources;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getReadTime() {
        return readTime;
    }

    public void setReadTime(LocalDateTime readTime) {
        this.readTime = readTime;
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

