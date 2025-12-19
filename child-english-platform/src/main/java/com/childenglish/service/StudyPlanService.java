package com.childenglish.service;

import com.childenglish.entity.StudyPlan;
import com.childenglish.mapper.StudyPlanMapper;
import com.childenglish.mapper.ParentChildRelationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudyPlanService {

    private static final Logger logger = LoggerFactory.getLogger(StudyPlanService.class);

    @Autowired
    private StudyPlanMapper studyPlanMapper;

    @Autowired
    private ParentChildRelationMapper parentChildRelationMapper;

    /**
     * 创建学习计划
     */
    public StudyPlan createPlan(Long parentId, Long childId, String planName, LocalDate startDate, LocalDate endDate, String goals) {
        // 验证家长和孩子的关系
        if (!parentChildRelationMapper.existsByParentIdAndChildId(parentId, childId)) {
            throw new RuntimeException("您没有权限为该学生创建学习计划");
        }
        // 验证日期
        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("开始日期不能晚于结束日期");
        }

        StudyPlan plan = new StudyPlan(parentId, childId, planName, startDate, endDate, goals);
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());

        int result = studyPlanMapper.insert(plan);
        if (result > 0) {
            logger.info("学习计划创建成功: planId={}, parentId={}, childId={}, planName={}", 
                    plan.getPlanId(), parentId, childId, planName);
            return plan;
        } else {
            throw new RuntimeException("创建学习计划失败");
        }
    }

    @Transactional
    public List<StudyPlan> createPlansBatch(Long parentId, Long childId, String planName, List<LocalDate> dates, String module, Integer duration, String goals) {
        if (!parentChildRelationMapper.existsByParentIdAndChildId(parentId, childId)) {
            throw new RuntimeException("您没有权限为该学生创建学习计划");
        }
        if (dates == null || dates.isEmpty()) {
            throw new RuntimeException("创建日期不能为空");
        }
        if (dates.size() > 365) {
            throw new RuntimeException("一次最多创建365天任务");
        }
        if (planName == null || planName.trim().isEmpty()) {
            throw new RuntimeException("计划名称不能为空");
        }

        String safeModule = (module == null || module.trim().isEmpty()) ? "other" : module;
        Integer safeDuration = duration == null ? 15 : duration;
        String safeGoals = goals == null ? "" : goals;

        List<StudyPlan> created = new ArrayList<>();
        for (LocalDate date : dates) {
            if (date == null) {
                continue;
            }
            StudyPlan plan = new StudyPlan(parentId, childId, planName, date, date, safeGoals);
            plan.setModule(safeModule);
            plan.setDuration(safeDuration);
            plan.setCreateTime(LocalDateTime.now());
            plan.setUpdateTime(LocalDateTime.now());

            int result = studyPlanMapper.insert(plan);
            if (result <= 0) {
                throw new RuntimeException("创建学习计划失败");
            }
            created.add(plan);
        }

        logger.info("批量创建学习计划成功: parentId={}, childId={}, planName={}, createdCount={}", parentId, childId, planName, created.size());
        return created;
    }

    /**
     * 根据ID查询学习计划
     */
    public StudyPlan getPlanById(Long planId) {
        return studyPlanMapper.findById(planId);
    }

    /**
     * 根据家长ID查询学习计划列表
     */
    public List<StudyPlan> getPlansByParentId(Long parentId) {
        return studyPlanMapper.findByParentId(parentId);
    }

    /**
     * 根据学生ID查询学习计划列表
     */
    public List<StudyPlan> getPlansByChildId(Long childId) {
        return studyPlanMapper.findByChildId(childId);
    }

    /**
     * 根据家长ID和学生ID查询学习计划列表
     */
    public List<StudyPlan> getPlansByParentIdAndChildId(Long parentId, Long childId) {
        return studyPlanMapper.findByParentIdAndChildId(parentId, childId);
    }

    /**
     * 更新学习计划
     */
    public StudyPlan updatePlan(Long planId, String planName, LocalDate startDate, LocalDate endDate, String goals) {
        StudyPlan plan = studyPlanMapper.findById(planId);
        if (plan == null) {
            throw new RuntimeException("学习计划不存在");
        }

        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("开始日期不能晚于结束日期");
        }

        plan.setPlanName(planName);
        plan.setStartDate(startDate);
        plan.setEndDate(endDate);
        plan.setGoals(goals);
        plan.setUpdateTime(LocalDateTime.now());

        int result = studyPlanMapper.update(plan);
        if (result > 0) {
            logger.info("学习计划更新成功: planId={}", planId);
            return plan;
        } else {
            throw new RuntimeException("更新学习计划失败");
        }
    }

    /**
     * 更新学习计划（包含模块与时长，用于每日任务）
     */
    public StudyPlan updatePlanWithTaskFields(Long planId, String planName, LocalDate startDate, LocalDate endDate, String module, Integer duration, String goals) {
        StudyPlan plan = studyPlanMapper.findById(planId);
        if (plan == null) {
            throw new RuntimeException("学习计划不存在");
        }

        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("开始日期不能晚于结束日期");
        }

        plan.setPlanName(planName);
        plan.setStartDate(startDate);
        plan.setEndDate(endDate);
        plan.setModule(module);
        plan.setDuration(duration);
        plan.setGoals(goals);
        plan.setUpdateTime(LocalDateTime.now());

        int result = studyPlanMapper.update(plan);
        if (result > 0) {
            logger.info("学习计划更新成功(含任务字段): planId={}", planId);
            return plan;
        } else {
            throw new RuntimeException("更新学习计划失败");
        }
    }

    /**
     * 删除学习计划
     */
    public void deletePlan(Long planId) {
        int result = studyPlanMapper.deleteById(planId);
        if (result > 0) {
            logger.info("学习计划删除成功: planId={}", planId);
        } else {
            throw new RuntimeException("删除学习计划失败");
        }
    }
    
    /**
     * 完成学习计划
     */
    public void completePlan(Long planId, Long childId, String completionImage) {
        // 验证计划是否存在且属于该学生
        StudyPlan plan = studyPlanMapper.findById(planId);
        if (plan == null) {
            throw new RuntimeException("学习计划不存在");
        }
        
        if (!plan.getChildId().equals(childId)) {
            throw new RuntimeException("您没有权限完成此学习计划");
        }
        
        if ("1".equals(plan.getStatus())) {
            throw new RuntimeException("该学习计划已经完成");
        }
        
        // 更新计划状态为已完成
        int result = studyPlanMapper.completePlan(planId, completionImage, LocalDateTime.now());
        if (result > 0) {
            logger.info("学习计划完成成功: planId={}, childId={}, completionImage={}", planId, childId, completionImage);
        } else {
            throw new RuntimeException("完成学习计划失败");
        }
    }
}

