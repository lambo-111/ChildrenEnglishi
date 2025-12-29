package com.childenglish.entity;

import java.time.LocalDateTime;

public class AudioLibrary {
    private Long id;
    private String title;
    private String description;
    private String audioUrl;
    private String audioFileName;
    private String audioType; // children_song（儿歌）、story（故事）、nursery_rhyme（歌谣）
    private String difficulty; // simple（简单）、medium（中等）、hard（困难）
    private Integer duration; // 音频时长（秒）
    private Long fileSize;
    private String uploadUser;
    private Integer reviewStatus; // 0=待审核, 1=已通过, 2=已拒绝
    private String reviewReason;
    private String reviewer;
    private LocalDateTime reviewTime;
    private Integer displayOrder;
    private Integer status; // 0=禁用, 1=启用
    private String lyrics; // 歌词内容（JSON格式，包含时间轴）
    private Integer lyricsStatus; // 歌词状态：0=未识别, 1=识别中, 2=已识别, 3=识别失败
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 构造函数
    public AudioLibrary() {}

    public AudioLibrary(String title, String description, String audioUrl, String audioFileName, 
                       String audioType, String difficulty) {
        this.title = title;
        this.description = description;
        this.audioUrl = audioUrl;
        this.audioFileName = audioFileName;
        this.audioType = audioType;
        this.difficulty = difficulty;
        this.displayOrder = 0;
        this.status = 1;
        this.reviewStatus = 0;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public String getAudioFileName() {
        return audioFileName;
    }

    public void setAudioFileName(String audioFileName) {
        this.audioFileName = audioFileName;
    }

    public String getAudioType() {
        return audioType;
    }

    public void setAudioType(String audioType) {
        this.audioType = audioType;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getUploadUser() {
        return uploadUser;
    }

    public void setUploadUser(String uploadUser) {
        this.uploadUser = uploadUser;
    }

    public Integer getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(Integer reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }

    public String getReviewer() {
        return reviewer;
    }

    public void setReviewer(String reviewer) {
        this.reviewer = reviewer;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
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

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public Integer getLyricsStatus() {
        return lyricsStatus;
    }

    public void setLyricsStatus(Integer lyricsStatus) {
        this.lyricsStatus = lyricsStatus;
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
        return "AudioLibrary{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", audioType='" + audioType + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", reviewStatus=" + reviewStatus +
                '}';
    }
}

