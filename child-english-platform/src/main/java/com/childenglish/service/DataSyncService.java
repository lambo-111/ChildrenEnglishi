package com.childenglish.service;

import com.childenglish.entity.DataSyncConfig;
import com.childenglish.entity.DataSyncRecord;
import com.childenglish.entity.DataSyncTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 数据同步服务（ETL）
 * 负责业务数据库和统计数据库之间的数据同步
 */
@Service
public class DataSyncService {

    private static final Logger logger = LoggerFactory.getLogger(DataSyncService.class);

    @Autowired
    @Qualifier("businessJdbcTemplate") // 业务数据库
    private JdbcTemplate businessJdbcTemplate;

    @Autowired
    @Qualifier("statisticsJdbcTemplate") // 统计数据库
    private JdbcTemplate statisticsJdbcTemplate;

    @Autowired
    private RedisService redisService;

    // 同步状态常量
    public static final String SYNC_STATUS_PENDING = "PENDING";
    public static final String SYNC_STATUS_RUNNING = "RUNNING";
    public static final String SYNC_STATUS_SUCCESS = "SUCCESS";
    public static final String SYNC_STATUS_FAILED = "FAILED";
    public static final String SYNC_STATUS_SYNCED = "SYNCED";

    // 同步类型常量
    public static final String SYNC_TYPE_INCREMENTAL = "INCREMENTAL";
    public static final String SYNC_TYPE_FULL = "FULL";

    /**
     * 执行增量同步
     * @param config 同步配置
     * @return 同步任务ID
     */
    @Transactional
    public Long executeIncrementalSync(DataSyncConfig config) {
        logger.info("开始执行增量同步: sourceTable={}, targetTable={}", 
                config.getSourceTable(), config.getTargetTable());

        // 创建同步任务
        Long taskId = createSyncTask(config, SYNC_TYPE_INCREMENTAL);
        
        try {
            // 更新任务状态为执行中
            updateTaskStatus(taskId, SYNC_STATUS_RUNNING, null);

            // 获取上次同步时间（从Redis或数据库获取）
            Date lastSyncTime = getLastSyncTime(config.getSourceTable());
            
            // 查询需要同步的数据
            String sql = buildIncrementalQuery(config, lastSyncTime);
            List<Map<String, Object>> dataList = businessJdbcTemplate.queryForList(sql);

            logger.info("查询到 {} 条待同步数据", dataList.size());

            // 批量同步数据
            int batchSize = config.getBatchSize() != null ? config.getBatchSize() : 1000;
            long syncCount = 0;
            
            for (int i = 0; i < dataList.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, dataList.size());
                List<Map<String, Object>> batch = dataList.subList(i, endIndex);
                
                syncBatch(config, batch, taskId);
                syncCount += batch.size();
                
                logger.info("已同步 {}/{} 条数据", syncCount, dataList.size());
            }

            // 更新任务状态为成功
            updateTaskStatus(taskId, SYNC_STATUS_SUCCESS, syncCount);
            
            // 更新最后同步时间
            updateLastSyncTime(config.getSourceTable(), new Date());

            logger.info("增量同步完成: taskId={}, syncCount={}", taskId, syncCount);
            return taskId;

        } catch (Exception e) {
            logger.error("增量同步失败: taskId={}", taskId, e);
            updateTaskStatus(taskId, SYNC_STATUS_FAILED, 0L);
            updateTaskError(taskId, e.getMessage());
            throw new RuntimeException("增量同步失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行全量同步
     * @param config 同步配置
     * @return 同步任务ID
     */
    @Transactional
    public Long executeFullSync(DataSyncConfig config) {
        logger.info("开始执行全量同步: sourceTable={}, targetTable={}", 
                config.getSourceTable(), config.getTargetTable());

        // 创建同步任务
        Long taskId = createSyncTask(config, SYNC_TYPE_FULL);
        
        try {
            // 更新任务状态为执行中
            updateTaskStatus(taskId, SYNC_STATUS_RUNNING, null);

            // 查询所有数据
            String sql = buildFullQuery(config);
            List<Map<String, Object>> dataList = businessJdbcTemplate.queryForList(sql);

            logger.info("查询到 {} 条待同步数据", dataList.size());

            // 清空目标表（全量同步）
            clearTargetTable(config.getTargetTable());

            // 批量同步数据
            int batchSize = config.getBatchSize() != null ? config.getBatchSize() : 1000;
            long syncCount = 0;
            
            for (int i = 0; i < dataList.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, dataList.size());
                List<Map<String, Object>> batch = dataList.subList(i, endIndex);
                
                syncBatch(config, batch, taskId);
                syncCount += batch.size();
                
                logger.info("已同步 {}/{} 条数据", syncCount, dataList.size());
            }

            // 更新任务状态为成功
            updateTaskStatus(taskId, SYNC_STATUS_SUCCESS, syncCount);
            
            // 更新最后同步时间
            updateLastSyncTime(config.getSourceTable(), new Date());

            logger.info("全量同步完成: taskId={}, syncCount={}", taskId, syncCount);
            return taskId;

        } catch (Exception e) {
            logger.error("全量同步失败: taskId={}", taskId, e);
            updateTaskStatus(taskId, SYNC_STATUS_FAILED, 0L);
            updateTaskError(taskId, e.getMessage());
            throw new RuntimeException("全量同步失败: " + e.getMessage(), e);
        }
    }

    /**
     * 批量同步数据
     */
    private void syncBatch(DataSyncConfig config, List<Map<String, Object>> batch, Long taskId) {
        for (Map<String, Object> row : batch) {
            try {
                // 获取主键ID
                Object id = row.get(getPrimaryKey(config.getSourceTable()));
                String sourceId = id != null ? id.toString() : UUID.randomUUID().toString();

                // 插入或更新目标表
                insertOrUpdateTarget(config, row);

                // 记录同步状态
                recordSyncStatus(config.getSourceTable(), sourceId, 
                        config.getSyncType(), SYNC_STATUS_SYNCED, taskId);

                // 更新业务表的同步标记
                updateSourceSyncStatus(config.getSourceTable(), sourceId, 
                        config.getSyncType(), SYNC_STATUS_SYNCED);

            } catch (Exception e) {
                logger.error("同步单条数据失败: sourceTable={}, sourceId={}", 
                        config.getSourceTable(), row.get("id"), e);
                
                // 记录同步失败
                Object id = row.get(getPrimaryKey(config.getSourceTable()));
                String sourceId = id != null ? id.toString() : "";
                recordSyncStatus(config.getSourceTable(), sourceId, 
                        config.getSyncType(), SYNC_STATUS_FAILED, taskId);
                updateSourceSyncStatus(config.getSourceTable(), sourceId, 
                        config.getSyncType(), SYNC_STATUS_FAILED);
            }
        }
    }

    /**
     * 构建增量查询SQL
     */
    private String buildIncrementalQuery(DataSyncConfig config, Date lastSyncTime) {
        StringBuilder sql = new StringBuilder("SELECT * FROM ").append(config.getSourceTable());
        
        if (lastSyncTime != null) {
            sql.append(" WHERE ").append(config.getSyncField())
               .append(" > '").append(new java.sql.Timestamp(lastSyncTime.getTime())).append("'");
        }
        
        if (config.getSyncCondition() != null && !config.getSyncCondition().isEmpty()) {
            if (lastSyncTime != null) {
                sql.append(" AND ");
            } else {
                sql.append(" WHERE ");
            }
            sql.append(config.getSyncCondition());
        }
        
        sql.append(" ORDER BY ").append(config.getSyncField());
        
        return sql.toString();
    }

    /**
     * 构建全量查询SQL
     */
    private String buildFullQuery(DataSyncConfig config) {
        StringBuilder sql = new StringBuilder("SELECT * FROM ").append(config.getSourceTable());
        
        if (config.getSyncCondition() != null && !config.getSyncCondition().isEmpty()) {
            sql.append(" WHERE ").append(config.getSyncCondition());
        }
        
        return sql.toString();
    }

    /**
     * 插入或更新目标表
     */
    private void insertOrUpdateTarget(DataSyncConfig config, Map<String, Object> row) {
        // 这里需要根据实际表结构动态生成INSERT或UPDATE语句
        // 简化实现：使用INSERT ... ON DUPLICATE KEY UPDATE
        // 实际使用时需要根据目标表结构调整
        
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(config.getTargetTable()).append(" (");
        StringBuilder values = new StringBuilder(" VALUES (");
        StringBuilder update = new StringBuilder(" ON DUPLICATE KEY UPDATE ");
        
        boolean first = true;
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (!first) {
                sql.append(", ");
                values.append(", ");
                update.append(", ");
            }
            sql.append(entry.getKey());
            values.append("?");
            update.append(entry.getKey()).append("=VALUES(").append(entry.getKey()).append(")");
            first = false;
        }
        
        sql.append(")").append(values).append(")").append(update);
        
        List<Object> params = new ArrayList<>(row.values());
        statisticsJdbcTemplate.update(sql.toString(), params.toArray());
    }

    /**
     * 清空目标表
     */
    private void clearTargetTable(String targetTable) {
        statisticsJdbcTemplate.update("TRUNCATE TABLE " + targetTable);
    }

    /**
     * 创建同步任务
     */
    private Long createSyncTask(DataSyncConfig config, String syncType) {
        String sql = "INSERT INTO data_sync_task (task_name, source_table, target_table, sync_type, sync_status, start_time) " +
                     "VALUES (?, ?, ?, ?, ?, NOW())";
        
        String taskName = config.getConfigName() + "_" + System.currentTimeMillis();
        businessJdbcTemplate.update(sql, taskName, config.getSourceTable(), 
                config.getTargetTable(), syncType, SYNC_STATUS_PENDING);
        
        // 获取插入的任务ID
        Long taskId = businessJdbcTemplate.queryForObject(
                "SELECT LAST_INSERT_ID()", Long.class);
        
        return taskId;
    }

    /**
     * 更新任务状态
     */
    private void updateTaskStatus(Long taskId, String status, Long syncCount) {
        String sql = "UPDATE data_sync_task SET sync_status = ?, sync_count = ?, " +
                     (SYNC_STATUS_RUNNING.equals(status) ? "start_time = NOW(), " : "") +
                     (SYNC_STATUS_SUCCESS.equals(status) || SYNC_STATUS_FAILED.equals(status) ? "end_time = NOW(), " : "") +
                     "update_time = NOW() WHERE task_id = ?";
        
        if (syncCount != null) {
            businessJdbcTemplate.update(sql, status, syncCount, taskId);
        } else {
            businessJdbcTemplate.update(sql.replace(", sync_count = ?", ""), status, taskId);
        }
    }

    /**
     * 更新任务错误信息
     */
    private void updateTaskError(Long taskId, String errorMessage) {
        String sql = "UPDATE data_sync_task SET error_message = ? WHERE task_id = ?";
        businessJdbcTemplate.update(sql, errorMessage, taskId);
    }

    /**
     * 记录同步状态
     */
    private void recordSyncStatus(String sourceTable, String sourceId, 
                                 String syncType, String syncStatus, Long taskId) {
        String sql = "INSERT INTO data_sync_record " +
                     "(source_table, source_id, sync_type, sync_status, sync_time, task_id, create_time) " +
                     "VALUES (?, ?, ?, ?, NOW(), ?, NOW()) " +
                     "ON DUPLICATE KEY UPDATE sync_status = ?, sync_time = NOW(), task_id = ?, update_time = NOW()";
        
        businessJdbcTemplate.update(sql, sourceTable, sourceId, syncType, syncStatus, taskId,
                syncStatus, taskId);
    }

    /**
     * 更新业务表的同步标记
     */
    private void updateSourceSyncStatus(String sourceTable, String sourceId, 
                                       String syncType, String syncStatus) {
        try {
            String sql = String.format("UPDATE %s SET sync_status = ?, sync_type = ?, sync_time = NOW() WHERE %s = ?",
                    sourceTable, getPrimaryKey(sourceTable));
            businessJdbcTemplate.update(sql, syncStatus, syncType, sourceId);
        } catch (Exception e) {
            logger.warn("更新业务表同步状态失败: sourceTable={}, sourceId={}", sourceTable, sourceId, e);
        }
    }

    /**
     * 获取主键字段名
     */
    private String getPrimaryKey(String tableName) {
        // 根据表名返回主键字段名
        Map<String, String> primaryKeys = new HashMap<>();
        primaryKeys.put("sys_user", "user_id");
        primaryKeys.put("sys_class", "class_id");
        primaryKeys.put("study_plan", "plan_id");
        primaryKeys.put("message", "id");
        // 添加更多表的映射...
        
        return primaryKeys.getOrDefault(tableName, "id");
    }

    /**
     * 获取上次同步时间
     */
    private Date getLastSyncTime(String sourceTable) {
        // 从Redis获取
        String key = "sync:last_time:" + sourceTable;
        Object obj = redisService.get(key);
        if (obj != null) {
            return new Date(Long.parseLong(obj.toString()));
        }
        
        // 从数据库获取最后一次成功同步的时间
        try {
            String sql = "SELECT MAX(end_time) FROM data_sync_task " +
                         "WHERE source_table = ? AND sync_status = 'SUCCESS'";
            Date lastTime = businessJdbcTemplate.queryForObject(sql, Date.class, sourceTable);
            return lastTime;
        } catch (Exception e) {
            logger.warn("获取上次同步时间失败: sourceTable={}", sourceTable, e);
            return null;
        }
    }

    /**
     * 更新最后同步时间
     */
    private void updateLastSyncTime(String sourceTable, Date syncTime) {
        String key = "sync:last_time:" + sourceTable;
        redisService.set(key, syncTime.getTime(), 30, java.util.concurrent.TimeUnit.DAYS);
    }

    /**
     * 查询同步状态
     * @param sourceTable 源表名
     * @param sourceId 源数据ID
     * @return 同步记录
     */
    public DataSyncRecord getSyncStatus(String sourceTable, String sourceId) {
        String sql = "SELECT * FROM data_sync_record WHERE source_table = ? AND source_id = ?";
        
        try {
            return businessJdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                DataSyncRecord record = new DataSyncRecord();
                record.setRecordId(rs.getLong("record_id"));
                record.setSourceTable(rs.getString("source_table"));
                record.setSourceId(rs.getString("source_id"));
                record.setSyncType(rs.getString("sync_type"));
                record.setSyncStatus(rs.getString("sync_status"));
                record.setSyncTime(rs.getTimestamp("sync_time"));
                record.setTaskId(rs.getLong("task_id"));
                record.setErrorMessage(rs.getString("error_message"));
                return record;
            }, sourceTable, sourceId);
        } catch (Exception e) {
            logger.warn("查询同步状态失败: sourceTable={}, sourceId={}", sourceTable, sourceId, e);
            return null;
        }
    }

    /**
     * 查询待同步数据数量
     */
    public Long getPendingSyncCount(String sourceTable) {
        String sql = "SELECT COUNT(*) FROM " + sourceTable + " WHERE sync_status = 'PENDING' OR sync_status IS NULL";
        return businessJdbcTemplate.queryForObject(sql, Long.class);
    }
}

