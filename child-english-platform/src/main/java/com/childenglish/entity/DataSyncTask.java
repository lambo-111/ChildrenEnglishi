package com.childenglish.entity;

import java.util.Date;

/**
 * 数据同步任务实体
 * 记录每次ETL同步任务的状态
 */
public class DataSyncTask {
    
    private Long taskId;
    private String taskName;
    private String sourceTable;
    private String targetTable;
    private String syncType; // INCREMENTAL=增量, FULL=全量
    private String syncStatus; // PENDING=待执行, RUNNING=执行中, SUCCESS=成功, FAILED=失败
    private Date startTime;
    private Date endTime;
    private Long syncCount;
    private String errorMessage;
    private Date watermarkFrom;
    private Date watermarkTo;
    private Date createTime;
    private Date updateTime;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getSourceTable() {
        return sourceTable;
    }

    public void setSourceTable(String sourceTable) {
        this.sourceTable = sourceTable;
    }

    public String getTargetTable() {
        return targetTable;
    }

    public void setTargetTable(String targetTable) {
        this.targetTable = targetTable;
    }

    public String getSyncType() {
        return syncType;
    }

    public void setSyncType(String syncType) {
        this.syncType = syncType;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Long getSyncCount() {
        return syncCount;
    }

    public void setSyncCount(Long syncCount) {
        this.syncCount = syncCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Date getWatermarkFrom() {
        return watermarkFrom;
    }

    public void setWatermarkFrom(Date watermarkFrom) {
        this.watermarkFrom = watermarkFrom;
    }

    public Date getWatermarkTo() {
        return watermarkTo;
    }

    public void setWatermarkTo(Date watermarkTo) {
        this.watermarkTo = watermarkTo;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}

