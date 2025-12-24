package com.childenglish.entity;

import java.util.Date;

/**
 * 数据同步记录实体
 * 记录每条数据的同步状态
 */
public class DataSyncRecord {
    
    private Long recordId;
    private String sourceTable;
    private String sourceId;
    private String syncType; // INCREMENTAL=增量, FULL=全量
    private String syncStatus; // PENDING=待同步, SYNCED=已同步, FAILED=同步失败
    private Date syncTime;
    private Date sourceUpdateTime;
    private Long taskId;
    private String errorMessage;
    private Date createTime;
    private Date updateTime;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public String getSourceTable() {
        return sourceTable;
    }

    public void setSourceTable(String sourceTable) {
        this.sourceTable = sourceTable;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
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

    public Date getSyncTime() {
        return syncTime;
    }

    public void setSyncTime(Date syncTime) {
        this.syncTime = syncTime;
    }

    public Date getSourceUpdateTime() {
        return sourceUpdateTime;
    }

    public void setSourceUpdateTime(Date sourceUpdateTime) {
        this.sourceUpdateTime = sourceUpdateTime;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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

