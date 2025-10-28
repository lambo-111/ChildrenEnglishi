package com.childenglish.entity;

import java.time.LocalDateTime;

public class ParentChildRelation {
    private Long id;
    private Long parentId;
    private Long childId;
    private LocalDateTime createTime;

    // 构造方法
    public ParentChildRelation() {
    }

    public ParentChildRelation(Long parentId, Long childId, LocalDateTime createTime) {
        this.parentId = parentId;
        this.childId = childId;
        this.createTime = createTime;
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}