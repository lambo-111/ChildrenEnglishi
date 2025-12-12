package com.childenglish.service;

import com.childenglish.entity.TeacherRecommendation;
import com.childenglish.mapper.TeacherRecommendationMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 教师推荐和指导服务
 */
@Service
public class TeacherRecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(TeacherRecommendationService.class);

    @Autowired
    private TeacherRecommendationMapper recommendationMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 保存并发送推荐/指导
     */
    @Transactional
    public TeacherRecommendation saveAndSend(Long teacherId, Long studentId, Long classId, 
                                            String type, String content, List<Map<String, Object>> resources) {
        try {
            TeacherRecommendation recommendation = new TeacherRecommendation();
            recommendation.setTeacherId(teacherId);
            recommendation.setStudentId(studentId);
            recommendation.setClassId(classId);
            recommendation.setType(type);
            recommendation.setContent(content);
            recommendation.setStatus("0");

            // 将资源列表转换为JSON字符串
            if (resources != null && !resources.isEmpty()) {
                try {
                    recommendation.setResources(objectMapper.writeValueAsString(resources));
                } catch (JsonProcessingException e) {
                    logger.error("转换资源为JSON失败", e);
                    recommendation.setResources("[]");
                }
            } else {
                recommendation.setResources("[]");
            }

            recommendationMapper.insert(recommendation);
            logger.info("保存推荐/指导成功: id={}, teacherId={}, studentId={}, classId={}, type={}, contentLength={}", 
                recommendation.getId(), teacherId, studentId, classId, type, 
                content != null ? content.length() : 0);
            return recommendation;
        } catch (Exception e) {
            logger.error("保存推荐/指导失败", e);
            throw new RuntimeException("保存推荐/指导失败: " + e.getMessage());
        }
    }

    /**
     * 批量保存并发送（给多个学生）
     */
    @Transactional
    public int batchSaveAndSend(Long teacherId, List<Long> studentIds, Long classId,
                                String type, String content, List<Map<String, Object>> resources) {
        int count = 0;
        for (Long studentId : studentIds) {
            try {
                saveAndSend(teacherId, studentId, classId, type, content, resources);
                count++;
            } catch (Exception e) {
                logger.error("批量保存失败: studentId={}", studentId, e);
            }
        }
        return count;
    }

    /**
     * 获取学生的推荐/指导列表
     */
    public List<TeacherRecommendation> getStudentRecommendations(Long studentId, String type) {
        logger.info("查询学生推荐/指导: studentId={}, type={}", studentId, type);
        List<TeacherRecommendation> result;
        if (type != null && !type.isEmpty()) {
            result = recommendationMapper.findByStudentIdAndType(studentId, type);
            logger.info("按类型查询结果: studentId={}, type={}, count={}", studentId, type, result != null ? result.size() : 0);
        } else {
            result = recommendationMapper.findByStudentId(studentId);
            logger.info("查询所有类型结果: studentId={}, count={}", studentId, result != null ? result.size() : 0);
            if (result != null && !result.isEmpty()) {
                // 记录类型分布
                java.util.Map<String, Long> typeCount = result.stream()
                    .collect(java.util.stream.Collectors.groupingBy(
                        r -> r.getType() != null ? r.getType() : "null",
                        java.util.stream.Collectors.counting()
                    ));
                logger.info("类型分布: {}", typeCount);
            }
        }
        return result;
    }

    /**
     * 获取教师的推荐/指导列表
     */
    public List<TeacherRecommendation> getTeacherRecommendations(Long teacherId) {
        return recommendationMapper.findByTeacherId(teacherId);
    }

    /**
     * 标记为已读
     */
    @Transactional
    public void markAsRead(Long id) {
        recommendationMapper.markAsRead(id);
    }

    /**
     * 删除推荐/指导
     */
    @Transactional
    public void delete(Long id) {
        recommendationMapper.deleteById(id);
    }
}

