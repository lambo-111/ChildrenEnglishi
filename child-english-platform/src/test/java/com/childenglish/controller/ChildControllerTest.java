package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.service.StudyPlanService;
import com.childenglish.service.FileStorageService;
import com.childenglish.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 学生板块（ChildController）Junit 测试。
 *
 * 说明：
 * - 每个用例都刻意用“理想行为”做断言，
 *   而当前实现大多是 200 + 错误字符串，
 *   所以这些测试会失败，从而暴露出潜在 bug。
 */
@WebMvcTest(ChildController.class)
public class ChildControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private com.childenglish.mapper.SysUserMapper sysUserMapper;

    @MockBean
    private StudyPlanService studyPlanService;

    @MockBean
    private FileStorageService fileStorageService;

    // 1. 未带 Authorization 获取学习计划
    @Test
    @DisplayName("未携带 Authorization 访问 /child/study-plans 不应返回 200（当前实现返回 200 + 用户未登录）")
    void getStudyPlansWithoutAuthHeader() throws Exception {
        mockMvc.perform(get("/child/study-plans"))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 2. token 无效获取学习计划
    @Test
    @DisplayName("token 无效访问 /child/study-plans 应视作未登录（当前实现只返回 200 + 文本）")
    void getStudyPlansWithInvalidToken() throws Exception {
        String fakeToken = "invalid-token";
        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(false);

        mockMvc.perform(get("/child/study-plans")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 3. token 用户不存在
    @Test
    @DisplayName("token 对应学生在数据库不存在时，应返回 4xx（当前实现仅返回 200 + 用户不存在）")
    void getStudyPlansWhenUserNotFound() throws Exception {
        String fakeToken = "student-token-deleted";
        Long childId = 101L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(childId);
        Mockito.when(sysUserMapper.findById(childId)).thenReturn(null);

        mockMvc.perform(get("/child/study-plans")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户不存在")));
    }

    // 4. 非学生角色访问学习计划接口
    @Test
    @DisplayName("非学生用户访问 /child/study-plans 应被禁止（当前实现只返回 200 + 错误字符串）")
    void getStudyPlansByNonStudentUser() throws Exception {
        String fakeToken = "parent-token";
        Long userId = 102L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(userId);

        SysUser parent = new SysUser();
        parent.setId(userId);
        parent.setUserType("01"); // 家长
        Mockito.when(sysUserMapper.findById(userId)).thenReturn(parent);

        mockMvc.perform(get("/child/study-plans")
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只有学生可以查看学习计划")));
    }

    // 5. 未带 Authorization 完成学习计划
    @Test
    @DisplayName("未携带 Authorization 调用完成学习计划接口，不应返回 200（当前实现返回 200 + 用户未登录）")
    void completeStudyPlanWithoutAuthHeader() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "ok.png",
                "image/png",
                "data".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", 201L)
                        .file(image))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 6. token 无效完成学习计划
    @Test
    @DisplayName("token 无效调用 /child/study-plans/{id}/complete 应视作未登录（当前实现只返回 200 + 文本）")
    void completeStudyPlanWithInvalidToken() throws Exception {
        String fakeToken = "invalid-complete-token";
        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(false);

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "ok.png",
                "image/png",
                "data".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", 202L)
                        .file(image)
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 7. 非学生角色完成学习计划
    @Test
    @DisplayName("非学生用户完成学习计划，应返回 403（当前实现只返回 200 + 错误字符串）")
    void completeStudyPlanByNonStudentUser() throws Exception {
        String fakeToken = "parent-complete-token";
        Long userId = 103L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(userId);

        SysUser parent = new SysUser();
        parent.setId(userId);
        parent.setUserType("01");
        Mockito.when(sysUserMapper.findById(userId)).thenReturn(parent);

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "ok.png",
                "image/png",
                "data".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", 203L)
                        .file(image)
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只有学生可以完成学习计划")));
    }

    // 8. 上传非图片文件完成学习计划
    @Test
    @DisplayName("完成学习计划时上传非图片文件，应返回 4xx（当前实现仅返回业务错误字符串）")
    void completeStudyPlanWithNonImageFile() throws Exception {
        String fakeToken = "student-non-image";
        Long childId = 104L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(childId);

        SysUser student = new SysUser();
        student.setId(childId);
        student.setUserType("02");
        Mockito.when(sysUserMapper.findById(childId)).thenReturn(student);

        MockMultipartFile txtFile = new MockMultipartFile(
                "image",
                "note.txt",
                "text/plain",
                "not image".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", 204L)
                        .file(txtFile)
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只能上传图片文件")));
    }

    // 9. 上传超过 5MB 的图片
    @Test
    @DisplayName("完成学习计划时上传超过 5MB 图片，应返回 4xx（当前实现只返回文本错误）")
    void completeStudyPlanWithTooLargeImage() throws Exception {
        String fakeToken = "student-big-image";
        Long childId = 105L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(childId);

        SysUser student = new SysUser();
        student.setId(childId);
        student.setUserType("02");
        Mockito.when(sysUserMapper.findById(childId)).thenReturn(student);

        byte[] bigBytes = new byte[6 * 1024 * 1024];
        MockMultipartFile bigImage = new MockMultipartFile(
                "image",
                "big.png",
                "image/png",
                bigBytes
        );

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", 205L)
                        .file(bigImage)
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("图片大小不能超过5MB")));
    }

    // 10. Service 抛异常时仍返回 200
    @Test
    @DisplayName("完成学习计划时底层抛异常，应返回 5xx（当前实现只返回 200 + 失败原因）")
    void completeStudyPlanWhenServiceThrows() throws Exception {
        String fakeToken = "student-service-error";
        Long childId = 106L;
        Long planId = 300L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(childId);

        SysUser student = new SysUser();
        student.setId(childId);
        student.setUserType("02");
        Mockito.when(sysUserMapper.findById(childId)).thenReturn(student);

        Mockito.doThrow(new RuntimeException("数据库异常"))
                .when(studyPlanService).completePlan(planId, childId, null);

        mockMvc.perform(multipart("/child/study-plans/{planId}/complete", planId)
                        .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().is5xxServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("数据库异常")));
    }
}

