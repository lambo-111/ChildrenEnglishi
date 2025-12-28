package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysUserMapper;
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

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 教师板块（TeacherController）的 JUnit 测试。
 *
 * 设计目标：
 * - 每条用例都假设“更合理的行为”，例如：
 *   - 未登录、权限不足 → 返回 401 / 403；
 *   - 参数错误 → 返回 400；
 * - 当前实现统一返回 200 + 错误字符串，因此这些测试会失败，
 *   从而直观暴露出潜在 bug。
 */
@WebMvcTest(TeacherController.class)
public class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private SysUserMapper sysUserMapper;

    // 1. 未携带 Authorization
    @Test
    @DisplayName("未携带 Authorization 访问 /teacher/update-info 不应返回 200（当前实现返回 200 + 用户未登录）")
    void updateTeacherInfoWithoutAuthHeader() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00");

        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 2. token 无效
    @Test
    @DisplayName("JWT 无效时应视作未登录（当前实现仍 200 + 用户未登录）")
    void updateTeacherInfoWithInvalidToken() throws Exception {
        String fakeToken = "expired-token";
        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(false);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00");
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户未登录")));
    }

    // 3. token 用户不存在
    @Test
    @DisplayName("token 对应老师在数据库不存在，应返回 4xx（当前实现仅返回 200 + 用户不存在）")
    void updateTeacherInfoWhenUserNotFound() throws Exception {
        String fakeToken = "teacher-deleted";
        Long teacherId = 201L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(null);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00");
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户不存在")));
    }

    // 4. 非老师角色访问
    @Test
    @DisplayName("非老师角色访问 /teacher/update-info 应返回 403（当前实现只返回 200 + 错误字符串）")
    void updateTeacherInfoByNonTeacherUser() throws Exception {
        String fakeToken = "parent-token";
        Long userId = 202L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(userId);

        SysUser parent = new SysUser();
        parent.setId(userId);
        parent.setUserType("01"); // 家长
        Mockito.when(sysUserMapper.findById(userId)).thenReturn(parent);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00");
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只有老师可以更新此信息")));
    }

    // 5. onlineTime 格式错误
    @Test
    @DisplayName("在线时间格式错误应返回 400（当前实现只返回 200 + 错误提示）")
    void updateTeacherInfoWithInvalidOnlineTimeFormat() throws Exception {
        String fakeToken = "teacher-invalid-time";
        Long teacherId = 203L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);

        SysUser teacher = new SysUser();
        teacher.setId(teacherId);
        teacher.setUserType("03");
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(teacher);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "19-22"); // 缺少分钟
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("在线时间格式不正确")));
    }

    // 6. onlineTime 包含非法字符（如 SQL 片段）
    @Test
    @DisplayName("在线时间包含非法字符时不应被接受（当前实现若正则被改弱将放行）")
    void updateTeacherInfoWithIllegalCharactersInOnlineTime() throws Exception {
        String fakeToken = "teacher-illegal-time";
        Long teacherId = 204L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);

        SysUser teacher = new SysUser();
        teacher.setId(teacherId);
        teacher.setUserType("03");
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(teacher);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00; DROP TABLE"); // 含非法字符
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("在线时间格式不正确")));
    }

    // 7. onlineTime 为空自动使用默认值（业务设计隐患）
    @Test
    @DisplayName("onlineTime 为空即使用默认值，理想上应提示不能为空")
    void updateTeacherInfoWithEmptyOnlineTime() throws Exception {
        String fakeToken = "teacher-empty-time";
        Long teacherId = 205L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);

        SysUser teacher = new SysUser();
        teacher.setId(teacherId);
        teacher.setUserType("03");
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(teacher);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", ""); // 空字符串
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("在线时间不能为空")));
    }

    // 8. 正则未限制小时/分钟范围（例如 99:99-99:99 被认为合法）
    @Test
    @DisplayName("在线时间为 99:99-99:99 等明显非法值，不应被视为合法（当前实现认为合法）")
    void updateTeacherInfoWithOutOfRangeTime() throws Exception {
        String fakeToken = "teacher-out-of-range-time";
        Long teacherId = 206L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);

        SysUser teacher = new SysUser();
        teacher.setId(teacherId);
        teacher.setUserType("03");
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(teacher);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "99:99-99:99");
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError());
    }

    // 9. token 有效但 userType 为空
    @Test
    @DisplayName("token 有效但 userType 为空，应视作未授权（当前实现仅返回 200 + 错误字符串）")
    void updateTeacherInfoWithNullUserType() throws Exception {
        String fakeToken = "teacher-null-type";
        Long teacherId = 207L;

        Mockito.when(jwtUtil.validateToken(fakeToken)).thenReturn(true);
        Mockito.when(jwtUtil.getUserIdFromToken(fakeToken)).thenReturn(teacherId);

        SysUser teacher = new SysUser();
        teacher.setId(teacherId);
        teacher.setUserType(null);
        Mockito.when(sysUserMapper.findById(teacherId)).thenReturn(teacher);

        Map<String, Object> payload = new HashMap<>();
        payload.put("onlineTime", "9:00-18:00");
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/teacher/update-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + fakeToken)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("只有老师可以更新此信息")));
    }

    // 10. 教师接口被错误地用 GET 调用
    @Test
    @DisplayName("教师接口不应被 GET 调用（如果 GET 也返回 200，说明设计存在问题）")
    void getRequestToUpdateInfoShouldFail() throws Exception {
        mockMvc.perform(get("/teacher/update-info"))
                .andExpect(status().is4xxClientError());
    }
}

