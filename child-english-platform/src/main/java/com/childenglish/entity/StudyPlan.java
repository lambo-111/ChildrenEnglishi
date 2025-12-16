package com.childenglish.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudyPlan {
    private Long planId;
    private Long parentId;
    private Long childId;
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String module; // 所属模块
    private Integer duration; // 预计时长（分钟）
    private String goals;
    private String status; // 0=进行中, 1=已完成, 2=已取消
    private String completionImage; // 完成证明图片URL
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 构造方法
    public StudyPlan() {
    }

    public StudyPlan(Long parentId, Long childId, String planName, LocalDate startDate, LocalDate endDate, String goals) {
        this.parentId = parentId;
        this.childId = childId;
        this.planName = planName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.goals = goals;
        this.module = "other";
        this.duration = 15;
        this.status = "0";
    }

    // Getter和Setter方法
    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getGoals() {
        return goals;
    }

    public void setGoals(String goals) {
        this.goals = goals;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCompletionImage() {
        return completionImage;
    }

    public void setCompletionImage(String completionImage) {
        this.completionImage = completionImage;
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

