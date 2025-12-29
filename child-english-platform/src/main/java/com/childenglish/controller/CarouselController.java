package com.childenglish.controller;

import com.childenglish.entity.CarouselSlide;
import com.childenglish.service.CarouselService;
import com.childenglish.service.FileStorageService;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
//前端技术栈Vue.js 3 - 组件化框架，CSS3 Transform - 轮播动画，Flexbox布局 - 响应式设计，Axios - HTTP请求，ES6+ - 现代JavaScript
//后端技术栈Spring Boot - RESTful API，MySQL - 数据存储，MultipartFile - 文件上传，FileStorageService - 文件管理

@RestController
@RequestMapping("/carousel")
public class CarouselController {

    private static final Logger logger = LoggerFactory.getLogger(CarouselController.class);

    @Autowired
    private CarouselService carouselService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 获取所有启用的轮播图
     */
    @GetMapping("/slides")
    public R<List<CarouselSlide>> getEnabledSlides() {
        try {
            List<CarouselSlide> slides = carouselService.getEnabledSlides();
            return R.<List<CarouselSlide>>ok("获取成功").data(slides);
        } catch (Exception e) {
            logger.error("获取轮播图失败", e);
            return R.<List<CarouselSlide>>error("获取轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有轮播图（管理员用）
     */
    @GetMapping("/slides/all")
    public R<List<CarouselSlide>> getAllSlides() {
        try {
            List<CarouselSlide> slides = carouselService.getAllSlides();
            return R.<List<CarouselSlide>>ok("获取成功").data(slides);
        } catch (Exception e) {
            logger.error("获取轮播图失败", e);
            return R.<List<CarouselSlide>>error("获取轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取轮播图
     */
    @GetMapping("/slides/{id}")
    public R<CarouselSlide> getSlideById(@PathVariable Long id) {
        try {
            CarouselSlide slide = carouselService.getSlideById(id);
            if (slide == null) {
                return R.<CarouselSlide>error("轮播图不存在");
            }
            return R.<CarouselSlide>ok("获取成功").data(slide);
        } catch (Exception e) {
            logger.error("获取轮播图失败", e);
            return R.<CarouselSlide>error("获取轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 添加轮播图（上传图片）
     */
    //文件上传与验证：严格的文件类型验证和安全存储
    @PostMapping("/slides")
    public R<CarouselSlide> addSlide(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "subtitle", required = false) String subtitle,
            @RequestParam("image") MultipartFile imageFile,
            @RequestParam(value = "displayOrder", defaultValue = "0") Integer displayOrder) {
        try {
            if (imageFile == null || imageFile.isEmpty()) {
                return R.<CarouselSlide>error("图片文件不能为空");
            }

            // 验证文件类型
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return R.<CarouselSlide>error("请上传图片文件");
            }

            // 上传图片文件
            String fileName = fileStorageService.storeFile(imageFile, "carousel");
            String imageUrl = "/file/download/" + fileName;

            // 创建轮播图对象
            CarouselSlide slide = new CarouselSlide();
            slide.setTitle(title);
            slide.setSubtitle(subtitle);
            slide.setImageUrl(imageUrl);
            slide.setImageFileName(fileName);
            slide.setDisplayOrder(displayOrder);
            slide.setStatus(1);

            // 保存到数据库
            CarouselSlide savedSlide = carouselService.addSlide(slide);

            logger.info("轮播图添加成功: id={}, title={}", savedSlide.getId(), savedSlide.getTitle());
            return R.<CarouselSlide>ok("轮播图添加成功").data(savedSlide);

        } catch (Exception e) {
            logger.error("添加轮播图失败", e);
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.isEmpty()) {
                errorMessage = e.getClass().getSimpleName();
            }
            // 如果是数据库相关错误，提供更友好的提示
            if (errorMessage.contains("Table") && errorMessage.contains("doesn't exist")) {
                errorMessage = "数据库表不存在，请先执行数据库初始化脚本";
            } else if (errorMessage.contains("SQL")) {
                errorMessage = "数据库操作失败，请检查数据库连接和表结构";
            }
            return R.<CarouselSlide>error("添加轮播图失败: " + errorMessage);
        }
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/slides/{id}")
    public R<CarouselSlide> updateSlide(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "subtitle", required = false) String subtitle,
            @RequestParam(value = "image", required = false) MultipartFile imageFile,
            @RequestParam(value = "displayOrder", required = false) Integer displayOrder,
            @RequestParam(value = "status", required = false) Integer status) {
        try {
            CarouselSlide slide = carouselService.getSlideById(id);
            if (slide == null) {
                return R.<CarouselSlide>error("轮播图不存在");
            }

            // 更新字段
            if (title != null) {
                slide.setTitle(title);
            }
            if (subtitle != null) {
                slide.setSubtitle(subtitle);
            }
            if (displayOrder != null) {
                slide.setDisplayOrder(displayOrder);
            }
            if (status != null) {
                slide.setStatus(status);
            }

            // 如果上传了新图片，更新图片
            if (imageFile != null && !imageFile.isEmpty()) {
                String contentType = imageFile.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return R.<CarouselSlide>error("请上传图片文件");
                }

                String fileName = fileStorageService.storeFile(imageFile, "carousel");
                slide.setImageUrl("/file/download/" + fileName);
                slide.setImageFileName(fileName);
            }

            // 更新数据库
            CarouselSlide updatedSlide = carouselService.updateSlide(slide);

            logger.info("轮播图更新成功: id={}", id);
            return R.<CarouselSlide>ok("轮播图更新成功").data(updatedSlide);

        } catch (Exception e) {
            logger.error("更新轮播图失败", e);
            return R.<CarouselSlide>error("更新轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/slides/{id}")
    public R<Void> deleteSlide(@PathVariable Long id) {
        try {
            boolean deleted = carouselService.deleteSlide(id);
            if (deleted) {
                logger.info("轮播图删除成功: id={}", id);
                return R.<Void>ok("轮播图删除成功");
            } else {
                return R.<Void>error("轮播图不存在或删除失败");
            }
        } catch (Exception e) {
            logger.error("删除轮播图失败", e);
            return R.<Void>error("删除轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 更新轮播图状态
     */
    @PutMapping("/slides/{id}/status")
    public R<Void> updateSlideStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean updated = carouselService.updateSlideStatus(id, status);
            if (updated) {
                return R.<Void>ok("状态更新成功");
            } else {
                return R.<Void>error("轮播图不存在或更新失败");
            }
        } catch (Exception e) {
            logger.error("更新轮播图状态失败", e);
            return R.<Void>error("更新状态失败: " + e.getMessage());
        }
    }
}

