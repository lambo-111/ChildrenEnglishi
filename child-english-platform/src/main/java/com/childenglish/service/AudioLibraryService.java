package com.childenglish.service;

import com.childenglish.entity.AudioLibrary;
import com.childenglish.mapper.AudioLibraryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AudioLibraryService {

    @Autowired
    private AudioLibraryMapper audioLibraryMapper;

    /**
     * 获取所有已审核通过的音频（用于前端显示）
     */
    public List<AudioLibrary> getApprovedAudios() {
        return audioLibraryMapper.findAllApproved();
    }

    /**
     * 获取待审核的音频（管理员用）
     */
    public List<AudioLibrary> getPendingReviewAudios() {
        return audioLibraryMapper.findPendingReview();
    }

    /**
     * 获取所有音频（用于统计）
     */
    public List<AudioLibrary> getAllAudios() {
        return audioLibraryMapper.findAll();
    }

    /**
     * 根据上传用户获取音频列表
     */
    public List<AudioLibrary> getAudiosByUploadUser(String uploadUser) {
        return audioLibraryMapper.findByUploadUser(uploadUser);
    }

    /**
     * 根据ID获取音频
     */
    public AudioLibrary getAudioById(Long id) {
        return audioLibraryMapper.findById(id);
    }

    /**
     * 添加音频到音频库
     */
    public AudioLibrary addAudio(AudioLibrary audioLibrary) {
        if (audioLibrary.getDisplayOrder() == null) {
            audioLibrary.setDisplayOrder(0);
        }
        if (audioLibrary.getStatus() == null) {
            audioLibrary.setStatus(1);
        }
        if (audioLibrary.getReviewStatus() == null) {
            audioLibrary.setReviewStatus(0); // 默认待审核
        }
        audioLibraryMapper.insert(audioLibrary);
        return audioLibrary;
    }

    /**
     * 更新音频信息
     */
    public AudioLibrary updateAudio(AudioLibrary audioLibrary) {
        audioLibraryMapper.update(audioLibrary);
        return audioLibraryMapper.findById(audioLibrary.getId());
    }

    /**
     * 删除音频
     */
    public boolean deleteAudio(Long id) {
        return audioLibraryMapper.deleteById(id) > 0;
    }

    /**
     * 审核音频
     */
    public boolean reviewAudio(Long id, Integer reviewStatus, String reviewReason, String reviewer) {
        LocalDateTime reviewTime = LocalDateTime.now();
        return audioLibraryMapper.updateReviewStatus(id, reviewStatus, reviewReason, reviewer, reviewTime) > 0;
    }
}

