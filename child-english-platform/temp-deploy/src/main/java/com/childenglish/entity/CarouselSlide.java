package com.childenglish.entity;

import java.time.LocalDateTime;

public class CarouselSlide {
    private Long id;
    private String title;
    private String subtitle;
    private String imageUrl;
    private String imageFileName;
    private Integer displayOrder;
    private Integer status; // 0=禁用, 1=启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 构造函数
    public CarouselSlide() {}

    public CarouselSlide(String title, String subtitle, String imageUrl, String imageFileName) {
        this.title = title;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
        this.imageFileName = imageFileName;
        this.displayOrder = 0;
        this.status = 1;
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageFileName() {
        return imageFileName;
    }

    public void setImageFileName(String imageFileName) {
        this.imageFileName = imageFileName;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "CarouselSlide{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", subtitle='" + subtitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", displayOrder=" + displayOrder +
                ", status=" + status +
                '}';
    }
}

