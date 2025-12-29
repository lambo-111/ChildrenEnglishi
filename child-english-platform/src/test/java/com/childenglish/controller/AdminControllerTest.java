package com.childenglish.controller;

import com.childenglish.entity.SysRolePermission;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.SysRoleMapper;
import com.childenglish.mapper.SysRolePermissionMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.mapper.FileInfoMapper;
import com.childenglish.service.AudioLibraryService;
import com.childenglish.service.FileStorageService;
import com.childenglish.service.LogService;
import com.childenglish.service.NotificationService;
import com.childenglish.service.OnlineUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 核心技术：
 *
 * JUnit 5 - 现代Java测试框架：编写带漏洞检测逻辑的测试用例，自动化执行，断言验证代码是否存在越权 / 注入等漏洞，批量校验合规性。
 * Spring Boot Test - Spring应用测试支持
 * MockMvc - 模拟HTTP请求到Controller
 * Mockito - 创建模拟对象，隔离依赖
 * 这套测试系统通过负面测试用例（预期失败的测试）来发现实际代码中的安全漏洞，
 是典型的**静态应用安全测试(SAST)和动态应用安全测试(DAST)**的结合实现。
 * 管理员板块（AdminController）Junit 测试。
 *
 * 设计思路：
 * - 用 @WebMvcTest 只加载 AdminController；
 * - 用 @MockBean 模拟所有依赖；
 * - 每个用例使用“更合理的 HTTP 行为”作断言：
 *   - 参数错误 → 400；
 *   - 未找到资源 → 404；
 *   - 服务异常 → 5xx；
 * - 而当前实现普遍是返回 200 + 错误字符串，
 *   因此这些测试会失败，从而暴露 bug。
 */
@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SysRolePermissionMapper sysRolePermissionMapper;

    @MockBean
    private SysUserMapper sysUserMapper;

    @MockBean
    private SysRoleMapper sysRoleMapper;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private OnlineUserService onlineUserService;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private FileInfoMapper fileInfoMapper;

    @MockBean
    private AudioLibraryService audioLibraryService;

    @MockBean
    private LogService logService;

    // 1. 添加用户时用户名已存在
    @Test
    @DisplayName("添加用户时用户名已存在，不应返回 200（当前实现返回 200 + 用户名已存在）")
    void addUserWithExistingUsernameShouldNotReturn200() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", "admin1");
        payload.put("password", "Abc12345");
        payload.put("role", "admin");

        Mockito.when(sysUserMapper.countByUsername("admin1")).thenReturn(1);

        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/admin/user/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户名已存在")));
    }

    // 2. 删除用户时用户不存在
    @Test
    @DisplayName("删除用户时用户不存在，应返回 404（当前实现返回 200 + 用户不存在）")
    void deleteUserWhenUserNotFoundShouldNotReturn200() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", 1L);

        Mockito.when(sysUserMapper.findById(1L)).thenReturn(null);

        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/admin/user/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户不存在")));
    }

    // 3. 更新用户时用户不存在
    @Test
    @DisplayName("更新用户时用户不存在，应返回 404（当前实现返回 200 + 用户不存在）")
    void updateUserWhenUserNotFoundShouldNotReturn200() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", 2L);
        payload.put("username", "newName");

        Mockito.when(sysUserMapper.findById(2L)).thenReturn(null);

        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/admin/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户不存在")));
    }

    // 4. 验证权限时部分权限无效
    @Test
    @DisplayName("验证权限时包含无效权限，理想上应提示错误（当前实现直接返回 200）")
    void validatePermissionsWithSomeInvalidCodes() throws Exception {
        List<String> body = Arrays.asList("system:user:view", "invalid:perm");
        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/admin/permissions/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError());
    }

    // 5. 获取全部用户时 Mapper 抛异常
    @Test
    @DisplayName("获取全部用户时 Mapper 抛异常，应返回 5xx（当前实现返回 200 + 失败原因）")
    void getAllUsersWhenMapperThrowsShouldNotReturn200() throws Exception {
        Mockito.when(sysUserMapper.findAll()).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/admin/users/all"))
                .andExpect(status().is5xxServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("获取用户列表失败")));
    }

    // 6. 删除用户时数据库操作失败
    @Test
    @DisplayName("删除用户时数据库失败，应返回 5xx（当前实现返回 200 + 删除用户失败）")
    void deleteUserWhenDeleteFailsShouldNotReturn200() throws Exception {
        SysUser user = new SysUser();
        user.setId(3L);
        user.setUsername("toDelete");

        Mockito.when(sysUserMapper.findById(3L)).thenReturn(user);
        Mockito.when(sysRoleMapper.deleteUserRoleByUserId(3L)).thenReturn(1);
        Mockito.when(sysUserMapper.deleteById(3L)).thenReturn(0);

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", 3L);
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/admin/user/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is5xxServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户删除失败")));
    }

    // 7. 更新角色权限时数据库抛异常
    @Test
    @DisplayName("更新角色权限时数据库抛异常，应返回 5xx（当前实现返回 200 + 权限更新失败）")
    void updateRolePermissionsWhenDbErrorShouldNotReturn200() throws Exception {
        Long roleId = 10L;

        Mockito.when(sysRolePermissionMapper.deleteByRoleId(roleId))
                .thenThrow(new RuntimeException("DB error"));

        Map<String, Object> payload = new HashMap<>();
        payload.put("roleId", roleId);
        payload.put("permissions", Collections.singletonList("system:user:view"));
        String json = objectMapper.writeValueAsString(payload);

        mockMvc.perform(post("/admin/role/permissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is5xxServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("权限更新失败")));
    }

    // 8. 获取待审核内容时 FileInfoMapper 抛异常
    @Test
    @DisplayName("获取待审核内容时 FileInfoMapper 抛异常，应返回 5xx（当前实现返回 200 + 获取待审核内容失败）")
    void getPendingReviewItemsWhenMapperThrowsShouldNotReturn200() throws Exception {
        Mockito.when(fileInfoMapper.selectByReviewStatus(anyInt(), any()))
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/admin/review/pending"))
                .andExpect(status().is5xxServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("获取待审核内容失败")));
    }

    // 9. 审核通过时缺少 fileName
    @Test
    @DisplayName("审核通过时缺少 fileName，应返回 400（当前实现返回 200 + 文件名不能为空）")
    void approveContentWithoutFileNameShouldNotReturn200() throws Exception {
        Map<String, Object> body = new HashMap<>();
        // 不设置 fileName

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/admin/review/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("文件名不能为空")));
    }

    // 10. 审核通过时文件不存在
    @Test
    @DisplayName("审核通过时文件不存在，应返回 404（当前实现返回 200 + 文件不存在或更新失败）")
    void approveContentWhenFileNotFoundShouldNotReturn200() throws Exception {
        Mockito.when(fileInfoMapper.updateReviewStatus(eq("test.doc"), anyInt(), any(), any(), any()))
                .thenReturn(0);

        Map<String, Object> body = new HashMap<>();
        body.put("fileName", "test.doc");
        body.put("type", "courseware");

        String json = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/admin/review/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("文件不存在或更新失败")));
    }
}

