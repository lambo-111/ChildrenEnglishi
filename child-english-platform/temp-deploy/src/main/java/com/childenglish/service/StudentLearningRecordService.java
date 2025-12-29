package com.childenglish.service;

import com.childenglish.entity.StudentLearningRecord;
import com.childenglish.mapper.StudentLearningRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生学习记录服务
 */
@Service
public class StudentLearningRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentLearningRecordService.class);
    
    @Autowired
    private StudentLearningRecordMapper learningRecordMapper;
    
    /**
     * 保存或更新学习记录
     */
    public void saveLearningRecord(Long studentId, LocalDate studyDate, String moduleType,
                                   Integer studyTimeMinutes, Integer completedCount, Integer starsEarned,
                                   Integer progressPercent, String progressDetail) {
        try {
            Integer computedProgress = progressPercent != null ? progressPercent : calculateProgressByTime(studyTimeMinutes);
            StudentLearningRecord record = new StudentLearningRecord(
                studentId, studyDate, moduleType, studyTimeMinutes, completedCount, starsEarned,
                computedProgress, progressDetail
            );
            int result = learningRecordMapper.insertOrUpdate(record);
            logger.info("保存学习记录成功: studentId={}, date={}, module={}, time={}分钟, completed={}, stars={}, result={}", 
                studentId, studyDate, moduleType, studyTimeMinutes, completedCount, starsEarned, result);
        } catch (Exception e) {
            logger.error("保存学习记录失败: studentId={}, date={}, module={}", 
                studentId, studyDate, moduleType, e);
            throw new RuntimeException("保存学习记录失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 批量保存学习记录
     * 注意：如果同一天同一模块有多条记录，会合并（取最大值）
     */
    public void batchSaveLearningRecords(List<StudentLearningRecord> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        
        // 按学生ID、日期、模块类型分组，合并数据
        Map<String, StudentLearningRecord> mergedRecords = new HashMap<>();
        
        for (StudentLearningRecord record : records) {
            if (record.getProgressPercent() == null) {
                record.setProgressPercent(calculateProgressByTime(record.getStudyTimeMinutes()));
            }
            String key = record.getStudentId() + "_" + record.getStudyDate() + "_" + 
                        (record.getModuleType() != null ? record.getModuleType() : "other");
            
            if (mergedRecords.containsKey(key)) {
                // 合并记录：取最大值
                StudentLearningRecord existing = mergedRecords.get(key);
                existing.setStudyTimeMinutes(Math.max(
                    existing.getStudyTimeMinutes() != null ? existing.getStudyTimeMinutes() : 0,
                    record.getStudyTimeMinutes() != null ? record.getStudyTimeMinutes() : 0
                ));
                existing.setCompletedCount(Math.max(
                    existing.getCompletedCount() != null ? existing.getCompletedCount() : 0,
                    record.getCompletedCount() != null ? record.getCompletedCount() : 0
                ));
                existing.setStarsEarned(Math.max(
                    existing.getStarsEarned() != null ? existing.getStarsEarned() : 0,
                    record.getStarsEarned() != null ? record.getStarsEarned() : 0
                ));
                existing.setProgressPercent(Math.max(
                    existing.getProgressPercent() != null ? existing.getProgressPercent() : 0,
                    record.getProgressPercent() != null ? record.getProgressPercent() : 0
                ));
                if (record.getProgressDetail() != null) {
                    existing.setProgressDetail(record.getProgressDetail());
                }
            } else {
                mergedRecords.put(key, record);
            }
        }
        
        // 保存合并后的记录
        for (StudentLearningRecord record : mergedRecords.values()) {
            try {
                learningRecordMapper.insertOrUpdate(record);
            } catch (Exception e) {
                logger.error("批量保存学习记录失败: studentId={}, date={}, module={}", 
                    record.getStudentId(), record.getStudyDate(), record.getModuleType(), e);
            }
        }
        logger.info("批量保存学习记录完成，原始{}条，合并后{}条", records.size(), mergedRecords.size());
    }
    
    /**
     * 获取学生在指定时间范围内的学习统计
     */
    public Map<String, Object> getStudentLearningStats(Long studentId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            List<StudentLearningRecord> records = learningRecordMapper.findByStudentIdAndDateRange(
                studentId, startDate, endDate
            );
            
            // 确保进度存在
            records.forEach(r -> {
                if (r.getProgressPercent() == null) {
                    r.setProgressPercent(calculateProgressByTime(r.getStudyTimeMinutes()));
                }
            });
            
            // 计算总学习时长（所有模块）
            int totalStudyTime = records.stream()
                .mapToInt(r -> r.getStudyTimeMinutes() != null ? r.getStudyTimeMinutes() : 0)
                .sum();
            
            // 计算总完成内容数
            int totalCompleted = records.stream()
                .mapToInt(r -> r.getCompletedCount() != null ? r.getCompletedCount() : 0)
                .sum();
            
            // 计算总星星数
            int totalStars = records.stream()
                .mapToInt(r -> r.getStarsEarned() != null ? r.getStarsEarned() : 0)
                .sum();
            
            // 按模块统计
            Map<String, Integer> moduleTime = new HashMap<>();
            records.forEach(record -> {
                String module = record.getModuleType() != null ? record.getModuleType() : "other";
                int time = record.getStudyTimeMinutes() != null ? record.getStudyTimeMinutes() : 0;
                moduleTime.put(module, moduleTime.getOrDefault(module, 0) + time);
            });
            
            stats.put("studentId", studentId);
            stats.put("studyTimeMinutes", totalStudyTime);
            stats.put("completedCount", totalCompleted);
            stats.put("starsEarned", totalStars);
            stats.put("moduleTime", moduleTime);
            stats.put("recordCount", records.size());
            
        } catch (Exception e) {
            logger.error("获取学生学习统计失败: studentId={}, startDate={}, endDate={}", 
                studentId, startDate, endDate, e);
            stats.put("studyTimeMinutes", 0);
            stats.put("completedCount", 0);
            stats.put("starsEarned", 0);
        }
        
        return stats;
    }
    
    /**
     * 批量获取多个学生的学习统计
     */
    public Map<Long, Map<String, Object>> getStudentsLearningStats(List<Long> studentIds, 
                                                                    LocalDate startDate, 
                                                                    LocalDate endDate) {
        Map<Long, Map<String, Object>> result = new HashMap<>();
        
        try {
            // 先获取按模块分组的详细统计
            List<StudentLearningRecord> moduleStats = learningRecordMapper.findStatsByStudentIdsGroupByModule(
                studentIds, startDate, endDate
            );
            
            // 按学生ID和模块类型组织数据
            Map<Long, Map<String, StudentLearningRecord>> studentModuleMap = new HashMap<>();
            for (StudentLearningRecord record : moduleStats) {
                Long studentId = record.getStudentId();
                String moduleType = record.getModuleType();
                
                if (!studentModuleMap.containsKey(studentId)) {
                    studentModuleMap.put(studentId, new HashMap<>());
                }
                studentModuleMap.get(studentId).put(moduleType, record);
            }
            
            // 转换为前端需要的格式
            for (Long studentId : studentIds) {
                Map<String, Object> studentStats = new HashMap<>();
                studentStats.put("studentId", studentId);
                
                Map<String, Integer> moduleTime = new HashMap<>();
                Map<String, Integer> moduleCompleted = new HashMap<>();
                int totalTime = 0;
                int totalCompleted = 0;
                int totalStars = 0;
                
                if (studentModuleMap.containsKey(studentId)) {
                    Map<String, StudentLearningRecord> modules = studentModuleMap.get(studentId);
                    for (String moduleType : new String[]{"listening", "reading", "game"}) {
                        StudentLearningRecord moduleRecord = modules.get(moduleType);
                        if (moduleRecord != null) {
                            int time = moduleRecord.getStudyTimeMinutes() != null ? moduleRecord.getStudyTimeMinutes() : 0;
                            int completed = moduleRecord.getCompletedCount() != null ? moduleRecord.getCompletedCount() : 0;
                            int stars = moduleRecord.getStarsEarned() != null ? moduleRecord.getStarsEarned() : 0;
                            
                            moduleTime.put(moduleType, time);
                            moduleCompleted.put(moduleType, completed);
                            totalTime += time;
                            totalCompleted += completed;
                            totalStars += stars;
                        } else {
                            moduleTime.put(moduleType, 0);
                            moduleCompleted.put(moduleType, 0);
                        }
                    }
                } else {
                    // 没有记录的学生，所有模块都是0
                    moduleTime.put("listening", 0);
                    moduleTime.put("reading", 0);
                    moduleTime.put("game", 0);
                    moduleCompleted.put("listening", 0);
                    moduleCompleted.put("reading", 0);
                    moduleCompleted.put("game", 0);
                }
                
                studentStats.put("studyTimeMinutes", totalTime);
                studentStats.put("completedCount", totalCompleted);
                studentStats.put("starsEarned", totalStars);
                studentStats.put("moduleTime", moduleTime);
                studentStats.put("moduleCompleted", moduleCompleted);
                
                result.put(studentId, studentStats);
                
                // 调试日志：输出学生统计明细
                logger.info("学生 {} 在 {} 到 {} 期间的学习统计: 时长={}分钟(听力={},阅读={},游戏={}), 完成={}, 星星={}", 
                    studentId, startDate, endDate, 
                    totalTime, moduleTime.get("listening"), moduleTime.get("reading"), moduleTime.get("game"),
                    totalCompleted, totalStars);
            }
            
        } catch (Exception e) {
            logger.error("批量获取学生学习统计失败: studentIds={}, startDate={}, endDate={}", 
                studentIds, startDate, endDate, e);
            
            // 如果查询失败，返回所有学生的0数据
            for (Long studentId : studentIds) {
                Map<String, Object> studentStats = new HashMap<>();
                studentStats.put("studentId", studentId);
                studentStats.put("studyTimeMinutes", 0);
                studentStats.put("completedCount", 0);
                studentStats.put("starsEarned", 0);
                Map<String, Integer> moduleTime = new HashMap<>();
                moduleTime.put("listening", 0);
                moduleTime.put("reading", 0);
                moduleTime.put("game", 0);
                studentStats.put("moduleTime", moduleTime);
                result.put(studentId, studentStats);
            }
        }
        
        return result;
    }
    
    /**
     * 获取学生在指定日期的学习记录
     */
    public List<StudentLearningRecord> getStudentLearningRecordsByDate(Long studentId, LocalDate studyDate) {
        return learningRecordMapper.findByStudentIdAndDate(studentId, studyDate);
    }
    
    /**
     * 获取学生在日期范围内的学习记录
     */
    public List<StudentLearningRecord> getStudentLearningRecordsByDate(Long studentId, LocalDate startDate, LocalDate endDate) {
        return learningRecordMapper.findByStudentIdAndDateRange(studentId, startDate, endDate);
    }
    
    /**
     * 按时长计算进度，30分钟算满100%
     */
    private int calculateProgressByTime(Integer studyTimeMinutes) {
        int minutes = studyTimeMinutes != null ? studyTimeMinutes : 0;
        int progress = (int) Math.round((minutes / 30.0) * 100);
        if (progress > 100) {
            progress = 100;
        }
        if (progress < 0) {
            progress = 0;
        }
        return progress;
    }
}

