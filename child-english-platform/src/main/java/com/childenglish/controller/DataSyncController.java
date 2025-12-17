package com.childenglish.controller;

import com.childenglish.entity.DataSyncConfig;
import com.childenglish.entity.DataSyncRecord;
import com.childenglish.entity.DataSyncTask;
import com.childenglish.service.DataSyncService;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据同步控制器
 * 提供ETL同步相关的API接口
 */
@RestController
@RequestMapping("/api/sync")
public class DataSyncController {

    private static final Logger logger = LoggerFactory.getLogger(DataSyncController.class);

    @Autowired
    private DataSyncService dataSyncService;

    /**
     * 执行增量同步
     */
    @PostMapping("/incremental")
    public R executeIncrementalSync(@RequestBody DataSyncConfig config) {
        try {
            Long taskId = dataSyncService.executeIncrementalSync(config);
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", taskId);
            result.put("message", "增量同步任务已启动");
            return R.ok("增量同步任务已启动").data(result);
        } catch (Exception e) {
            logger.error("执行增量同步失败", e);
            return R.error("增量同步失败: " + e.getMessage());
        }
    }

    /**
     * 执行全量同步
     */
    @PostMapping("/full")
    public R executeFullSync(@RequestBody DataSyncConfig config) {
        try {
            Long taskId = dataSyncService.executeFullSync(config);
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", taskId);
            result.put("message", "全量同步任务已启动");
            return R.ok("全量同步任务已启动").data(result);
        } catch (Exception e) {
            logger.error("执行全量同步失败", e);
            return R.error("全量同步失败: " + e.getMessage());
        }
    }

    /**
     * 查询数据同步状态
     * @param sourceTable 源表名
     * @param sourceId 源数据ID
     */
    @GetMapping("/status")
    public R getSyncStatus(@RequestParam String sourceTable, 
                          @RequestParam String sourceId) {
        try {
            DataSyncRecord record = dataSyncService.getSyncStatus(sourceTable, sourceId);
            if (record == null) {
                return R.error("未找到同步记录");
            }
            return R.ok("查询成功").data(record);
        } catch (Exception e) {
            logger.error("查询同步状态失败", e);
            return R.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 查询待同步数据数量
     */
    @GetMapping("/pending-count")
    public R getPendingSyncCount(@RequestParam String sourceTable) {
        try {
            Long count = dataSyncService.getPendingSyncCount(sourceTable);
            Map<String, Object> result = new HashMap<>();
            result.put("sourceTable", sourceTable);
            result.put("pendingCount", count);
            return R.ok("查询成功").data(result);
        } catch (Exception e) {
            logger.error("查询待同步数量失败", e);
            return R.error("查询失败: " + e.getMessage());
        }
    }
}

