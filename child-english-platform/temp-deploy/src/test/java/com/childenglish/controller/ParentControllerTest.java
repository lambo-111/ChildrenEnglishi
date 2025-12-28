package com.childenglish.controller;

import com.childenglish.entity.StudyPlan;
import com.childenglish.entity.SysClass;
import com.childenglish.entity.SysStudentClass;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysClassMapper;
import com.childenglish.mapper.SysStudentClassMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.service.ParentService;
import com.childenglish.service.StudyPlanService;
import com.childenglish.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 家长板块（ParentController）的 JUnit 测试。
 *
 * 设计思路：
 * - 用 @WebMvcTest 只加载 ParentController；
 * - 所有 Service/Mapper 用 @MockBean 模拟；
 * - 每个测试用“理想行为”断言（401/403/400/404/5xx），
 *   当前实现则是普遍 200 + 错误字符串或隐含逻辑问题，
 *   这样测试会失败，从而暴露出不少潜在 bug。
 */
@WebMvcTest(ParentController.class)
public class ParentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SysUserMapper sysUserMapper;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private StudyPlanService studyPlanService;

    @MockBean
    private ParentService parentService;

    @MockBean
    private SysStudentClassMapper sysStudentClassMapper;

    @MockBean
    private SysClassMapper sysClassMapper;

    // 1. 未携带 Authorization 获取孩子列表
    @Test
    @DisplayName("未携带 Authorization 调用 /parent/children 不应返回 200（当前实现 200 + 用户未登录）")
    void getChildrenWithoutAuthHeader() throws Exception {
        mockMvc.perform(get("/parent/children"))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 2. token 无效获取孩子列表
    @Test
    @DisplayName("token 无效访问 /parent/children 应视作未登录（当前实现 200 + 用户未登录）")
    void getChildrenWithInvalidToken() throws Exception {
        String fakeToken = "invalid-parent-token";
        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(false);

        mockMvc.perform(get("/parent/children")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 3. token 对应家长在数据库不存在
    @Test
    @DisplayName("token 对应家长不存在时，应返回 4xx（当前实现 200 + 用户不存在）")
    void getChildrenWhenUserNotFound() throws Exception {
        String fakeToken = "parent-deleted";
        Long parentId = 201L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(null);

        mockMvc.perform(get("/parent/children")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户不存在")));
    }

    // 4. 非家长角色调用 /parent/children
    @Test
    @DisplayName("非家长角色访问 /parent/children 应返回 403（当前实现 200 + 错误字符串）")
    void getChildrenByNonParentUser() throws Exception {
        String fakeToken = "child-token";
        Long userId = 202L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(userId);

        SysUser child = new SysUser();
        child.setId(userId);
        child.setUserType("02"); // 学生
        Mockito.when(sysUserMapper.findById(userId)).thenReturn(child);

        mockMvc.perform(get("/parent/children")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只有家长可以查看孩子列表")));
    }

    // 5. /parent/children 中年龄解析失败时年龄被默认为 0（潜在数据质量问题）
    @Test
    @DisplayName("孩子年龄范围解析失败时统一使用 0 岁，理想上应返回解析错误或忽略该字段")
    void getChildrenWithInvalidAgeRange() throws Exception {
        String fakeToken = "parent-age-range-invalid";
        Long parentId = 203L;
        Long childId = 301L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);

        // 有一个孩子
        Mockito.when(parentService.getAccessibleChildren(parentId))
                .thenReturn(Collections.singletonList(childId));

        SysUser child = new SysUser();
        child.setId(childId);
        child.setUsername("child1");
        Mockito.when(sysUserMapper.findById(childId)).thenReturn(child);

        // 班级年龄范围写成非法字符串
        SysStudentClass sc = new SysStudentClass();
        sc.setClassId(10L);
        Mockito.when(sysStudentClassMapper.findByStudentId(childId))
                .thenReturn(Collections.singletonList(sc));

        SysClass cls = new SysClass();
        cls.setAgeRange("abc"); // 非法
        Mockito.when(sysClassMapper.findById(10L)).thenReturn(cls);

        mockMvc.perform(get("/parent/children")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().isOk()) // 当前实现仍 200
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"age\":0")));
        // 理想行为：要么不返回 age 字段，要么给出解析错误提示。
    }

    // 6. 创建学习计划缺少 childId
    @Test
    @DisplayName("创建学习计划缺少 childId，应返回 400（当前实现可能抛 NPE 或 200 + 模糊错误）")
    void createStudyPlanWithoutChildIdShouldNotReturn200() throws Exception {
        String fakeToken = "parent-no-childId";
        Long parentId = 204L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);

        Map<String, Object> body = new HashMap<>();
        body.put("name", "计划");
        body.put("startDate", LocalDate.now().toString());
        body.put("endDate", LocalDate.now().plusDays(1).toString());

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/parent/study-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError());
    }

    // 7. 创建学习计划时 startDate > endDate
    @Test
    @DisplayName("创建学习计划时 startDate > endDate 应被前置校验（当前仅由 service 抛异常并包装成 200）")
    void createStudyPlanWithInvalidDateRange() throws Exception {
        String fakeToken = "parent-invalid-date";
        Long parentId = 205L;
        Long childId = 401L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);
        Mockito.when(parentService.hasChildPermission(parentId, childId)).thenReturn(true);

        Map<String, Object> body = new HashMap<>();
        body.put("childId", childId);
        body.put("name", "反向日期计划");
        body.put("startDate", "2025-12-31");
        body.put("endDate", "2025-01-01");

        String json = objectMapper.writeValueAsString(body);

        // 让 service 抛出“开始日期不能晚于结束日期”的异常
        Mockito.when(studyPlanService.createPlan(eq(parentId), eq(childId), anyString(),
                        any(LocalDate.class), any(LocalDate.class), anyString()))
                .thenThrow(new RuntimeException("开始日期不能晚于结束日期"));

        mockMvc.perform(post("/parent/study-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("开始日期不能晚于结束日期")));
    }

    // 8. 家长没有权限为该 childId 创建计划
    @Test
    @DisplayName("家长对 childId 没有权限时，应返回 403（当前实现 200 + 您没有权限为该学生创建学习计划）")
    void createStudyPlanForChildWithoutPermissionShouldNotReturn200() throws Exception {
        String fakeToken = "parent-no-permission";
        Long parentId = 206L;
        Long childId = 402L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);

        Mockito.when(parentService.hasChildPermission(parentId, childId)).thenReturn(false);

        Map<String, Object> body = new HashMap<>();
        body.put("childId", childId);
        body.put("name", "无权限计划");
        body.put("startDate", LocalDate.now().toString());
        body.put("endDate", LocalDate.now().plusDays(1).toString());

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/parent/study-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("您没有权限为该学生创建学习计划")));
    }

    // 9. 批量创建学习计划时任何一条失败，当前实现如何处理不清晰（可能仍返回 200）
    @Test
    @DisplayName("批量创建学习计划时某条失败，应整体失败或部分成功有明确标记（当前实现可能全部视为成功）")
    void createStudyPlansBatchWhenOneFailsShouldExposeIssue() throws Exception {
        String fakeToken = "parent-batch";
        Long parentId = 207L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);

        List<Map<String, Object>> plans = new ArrayList<>();
        Map<String, Object> p1 = new HashMap<>();
        p1.put("childId", 1L);
        p1.put("name", "p1");
        p1.put("startDate", LocalDate.now().toString());
        p1.put("endDate", LocalDate.now().plusDays(1).toString());
        Map<String, Object> p2 = new HashMap<>();
        p2.put("childId", 2L);
        p2.put("name", "p2");
        p2.put("startDate", LocalDate.now().toString());
        p2.put("endDate", LocalDate.now().minusDays(1).toString()); // 无效日期
        plans.add(p1);
        plans.add(p2);

        Map<String, Object> body = new HashMap<>();
        body.put("plans", plans);

        // 假定 service 在第二条抛异常
        Mockito.when(parentService.hasChildPermission(anyLong(), anyLong()))
                .thenReturn(true);
        Mockito.when(studyPlanService.createPlan(anyLong(), anyLong(), anyString(),
                        any(LocalDate.class), any(LocalDate.class), anyString()))
                .thenThrow(new RuntimeException("开始日期不能晚于结束日期"));

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/parent/study-plans/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is5xxServerError());
    }

    // 10. 更新家长信息时 onlineTime 格式错误
    @Test
    @DisplayName("更新家长信息时在线时间格式错误，应返回 400（当前实现 200 + 在线时间格式不正确）")
    void updateParentInfoWithInvalidOnlineTime() throws Exception {
        String fakeToken = "parent-invalid-time";
        Long parentId = 208L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(parentId);

        SysUser parent = new SysUser();
        parent.setId(parentId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(parentId)).thenReturn(parent);

        Map<String, Object> body = new HashMap<>();
        body.put("onlineTime", "19-22"); // 错误格式

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/parent/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("在线时间格式不正确")));
    }
}


