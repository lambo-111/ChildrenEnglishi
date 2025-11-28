package com.childenglish.controller;

import com.childenglish.entity.SysUser;
import com.childenglish.service.PictureBookService;
import com.childenglish.utils.R;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/learning")
public class LearningController {

    @Autowired
    private PictureBookService pictureBookService;

    @RequiresPermissions("learning:listening:view")
    @GetMapping("/listening")
    public R getListeningMaterials() {
        Map<String, Object> data = new HashMap<>();
        data.put("materials", new String[]{
                "儿童英语儿歌合集",
                "基础单词发音练习",
                "日常对话听力训练"
        });
        data.put("recommended", "儿童英语儿歌合集");
        return R.ok("获取磨耳朵材料成功").data(data);
    }

    /**
     * 获取推荐绘本列表（根据学生的基础和年龄段推荐）
     */
    @RequiresPermissions("learning:reading:view")
    @GetMapping("/reading/books")
    public R getRecommendedBooks() {
        try {
            // 获取当前登录用户
            Subject subject = SecurityUtils.getSubject();
            if (!subject.isAuthenticated()) {
                return R.error("用户未登录");
            }

            SysUser currentUser = (SysUser) subject.getPrincipal();
            if (currentUser == null) {
                return R.error("无法获取用户信息");
            }

            // 获取推荐绘本
            List<Map<String, Object>> books = pictureBookService.getRecommendedBooks(currentUser.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("books", books);
            return R.ok("获取推荐绘本成功").data(data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取推荐绘本失败: " + e.getMessage());
        }
    }

    /**
     * 获取绘本详情
     */
    @RequiresPermissions("learning:reading:view")
    @GetMapping("/reading/books/{bookId}")
    public R getBookDetail(@PathVariable Long bookId) {
        try {
            Map<String, Object> book = pictureBookService.getBookDetail(bookId);
            if (book == null) {
                return R.error("绘本不存在");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("book", book);
            return R.ok("获取绘本详情成功").data(data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取绘本详情失败: " + e.getMessage());
        }
    }

    /**
     * 更新阅读进度
     */
    @RequiresPermissions("learning:reading:view")
    @PostMapping("/reading/progress")
    public R updateReadingProgress(@RequestBody Map<String, Object> request) {
        try {
            // 获取当前登录用户
            Subject subject = SecurityUtils.getSubject();
            if (!subject.isAuthenticated()) {
                return R.error("用户未登录");
            }

            SysUser currentUser = (SysUser) subject.getPrincipal();
            if (currentUser == null) {
                return R.error("无法获取用户信息");
            }

            Long bookId = Long.valueOf(request.get("bookId").toString());
            Integer currentPage = Integer.valueOf(request.get("currentPage").toString());
            Integer totalPages = Integer.valueOf(request.get("totalPages").toString());

            pictureBookService.updateReadingProgress(currentUser.getId(), bookId, currentPage, totalPages);

            return R.ok("更新阅读进度成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("更新阅读进度失败: " + e.getMessage());
        }
    }

    @RequiresPermissions("learning:reading:view")
    @PostMapping("/reading/start")
    public R startReading(@RequestBody Map<String, Object> request) {
        String bookName = (String) request.get("bookName");
        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", "READ_" + System.currentTimeMillis());
        data.put("book", bookName);
        data.put("status", "reading");
        data.put("progress", 0);

        return R.ok("开始绘本阅读").data(data);
    }

    @RequiresPermissions("learning:game:view")
    @GetMapping("/game/levels")
    public R getGameLevels() {
        Map<String, Object> data = new HashMap<>();

        // 修正：使用HashMap代替Map.of
        Map<String, Object> level1 = new HashMap<>();
        level1.put("level", 1);
        level1.put("name", "字母认知");
        level1.put("completed", true);
        level1.put("stars", 3);

        Map<String, Object> level2 = new HashMap<>();
        level2.put("level", 2);
        level2.put("name", "单词配对");
        level2.put("completed", true);
        level2.put("stars", 2);

        Map<String, Object> level3 = new HashMap<>();
        level3.put("level", 3);
        level3.put("name", "句子构造");
        level3.put("completed", false);
        level3.put("stars", 0);

        data.put("levels", new Object[]{level1, level2, level3});
        return R.ok("获取游戏关卡成功").data(data);
    }
}