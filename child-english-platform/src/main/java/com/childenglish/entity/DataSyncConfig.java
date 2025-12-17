package com.childenglish.entity;

import java.util.Date;

/**
 * 数据同步配置实体
 * 配置ETL同步规则
 */
public class DataSyncConfig {
    
    private Long configId;
    private String configName;
    private String sourceTable;
    private String targetTable;
    private String syncType; // INCREMENTAL=增量, FULL=全量
    private String syncField; // 同步字段（用于增量同步的时间字段）
    private String syncCondition; // 同步条件（SQL WHERE条件）
    private Boolean enabled;
    private String cronExpression; // 定时任务表达式
    private Integer batchSize; // 批量同步大小
    private Date createTime;
    private Date updateTime;

    public Long getConfigId() {
        return configId;
    }

    public void setConfigId(Long configId) {
        this.configId = configId;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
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

    public String getSyncField() {
        return syncField;
    }

    public void setSyncField(String syncField) {
        this.syncField = syncField;
    }

    public String getSyncCondition() {
        return syncCondition;
    }

    public void setSyncCondition(String syncCondition) {
        this.syncCondition = syncCondition;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(Integer batchSize) {
        this.batchSize = batchSize;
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

