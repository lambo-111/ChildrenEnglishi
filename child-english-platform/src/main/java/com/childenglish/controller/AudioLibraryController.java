package com.childenglish.controller;

import com.childenglish.entity.AudioLibrary;
import com.childenglish.service.AudioLibraryService;
import com.childenglish.service.FileStorageService;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/audio-library")
public class AudioLibraryController {

    private static final Logger logger = LoggerFactory.getLogger(AudioLibraryController.class);

    @Autowired
    private AudioLibraryService audioLibraryService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private com.childenglish.service.LyricsRecognitionService lyricsRecognitionService;

    /**
     * 获取所有已审核通过的音频（用于前端显示）
     */
    @GetMapping("/audios")
    public R<List<AudioLibrary>> getApprovedAudios() {
        try {
            List<AudioLibrary> audios = audioLibraryService.getApprovedAudios();
            return R.<List<AudioLibrary>>ok("获取成功").data(audios);
        } catch (Exception e) {
            logger.error("获取音频库失败", e);
            return R.<List<AudioLibrary>>error("获取音频库失败: " + e.getMessage());
        }
    }

    /**
     * 获取待审核的音频（管理员用）
     */
    @GetMapping("/audios/pending")
    public R<List<AudioLibrary>> getPendingReviewAudios() {
        try {
            List<AudioLibrary> audios = audioLibraryService.getPendingReviewAudios();
            return R.<List<AudioLibrary>>ok("获取成功").data(audios);
        } catch (Exception e) {
            logger.error("获取待审核音频失败", e);
            return R.<List<AudioLibrary>>error("获取待审核音频失败: " + e.getMessage());
        }
    }

    /**
     * 根据上传用户获取音频列表
     */
    @GetMapping("/audios/user/{uploadUser}")
    public R<List<AudioLibrary>> getAudiosByUploadUser(@PathVariable String uploadUser) {
        try {
            logger.info("获取用户音频列表，uploadUser: {}", uploadUser);
            List<AudioLibrary> audios = audioLibraryService.getAudiosByUploadUser(uploadUser);
            logger.info("查询到音频数量: {}", audios != null ? audios.size() : 0);
            return R.<List<AudioLibrary>>ok("获取成功").data(audios);
        } catch (Exception e) {
            logger.error("获取用户音频失败", e);
            return R.<List<AudioLibrary>>error("获取用户音频失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取音频
     */
    @GetMapping("/audios/{id}")
    public R<AudioLibrary> getAudioById(@PathVariable Long id) {
        try {
            AudioLibrary audio = audioLibraryService.getAudioById(id);
            if (audio == null) {
                return R.<AudioLibrary>error("音频不存在");
            }
            return R.<AudioLibrary>ok("获取成功").data(audio);
        } catch (Exception e) {
            logger.error("获取音频失败", e);
            return R.<AudioLibrary>error("获取音频失败: " + e.getMessage());
        }
    }

    /**
     * 上传音频到音频库
     */
    @PostMapping("/audios")
    public R<AudioLibrary> addAudio(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam("audioType") String audioType,
            @RequestParam("difficulty") String difficulty,
            @RequestParam(value = "displayOrder", defaultValue = "0") Integer displayOrder,
            @RequestParam(value = "uploadUser", required = false) String uploadUser) {
        try {
            if (audioFile == null || audioFile.isEmpty()) {
                return R.<AudioLibrary>error("音频文件不能为空");
            }

            // 验证文件类型
            String contentType = audioFile.getContentType();
            if (contentType == null || !contentType.startsWith("audio/")) {
                return R.<AudioLibrary>error("请上传音频文件");
            }

            // 上传音频文件
            String fileName = fileStorageService.storeFile(audioFile, "audio-library");
            String audioUrl = "/file/download/" + fileName;

            // 创建音频库对象
            AudioLibrary audioLibrary = new AudioLibrary();
            audioLibrary.setTitle(title);
            audioLibrary.setDescription(description);
            audioLibrary.setAudioUrl(audioUrl);
            audioLibrary.setAudioFileName(fileName);
            audioLibrary.setAudioType(audioType);
            audioLibrary.setDifficulty(difficulty);
            audioLibrary.setFileSize(audioFile.getSize());
            audioLibrary.setDisplayOrder(displayOrder);
            audioLibrary.setUploadUser(uploadUser);
            audioLibrary.setReviewStatus(0); // 待审核
            audioLibrary.setStatus(1);
            audioLibrary.setLyricsStatus(0); // 歌词未识别

            logger.info("准备保存音频库，uploadUser: {}, title: {}", uploadUser, title);

            // 保存到数据库
            AudioLibrary savedAudio = audioLibraryService.addAudio(audioLibrary);

            logger.info("音频库添加成功: id={}, title={}, uploadUser={}", savedAudio.getId(), savedAudio.getTitle(), savedAudio.getUploadUser());
            
            // 异步识别歌词（不阻塞响应）
            new Thread(() -> {
                try {
                    logger.info("开始异步识别歌词，音频ID: {}", savedAudio.getId());
                    recognizeLyricsAsync(savedAudio.getId(), audioUrl);
                } catch (Exception e) {
                    logger.error("异步识别歌词失败", e);
                }
            }).start();
            return R.<AudioLibrary>ok("音频上传成功，等待审核").data(savedAudio);

        } catch (Exception e) {
            logger.error("添加音频库失败", e);
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.isEmpty()) {
                errorMessage = e.getClass().getSimpleName();
            }
            return R.<AudioLibrary>error("添加音频库失败: " + errorMessage);
        }
    }

    /**
     * 更新音频信息
     */
    @PutMapping("/audios/{id}")
    public R<AudioLibrary> updateAudio(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "audio", required = false) MultipartFile audioFile,
            @RequestParam(value = "audioType", required = false) String audioType,
            @RequestParam(value = "difficulty", required = false) String difficulty,
            @RequestParam(value = "displayOrder", required = false) Integer displayOrder,
            @RequestParam(value = "status", required = false) Integer status) {
        try {
            AudioLibrary audioLibrary = audioLibraryService.getAudioById(id);
            if (audioLibrary == null) {
                return R.<AudioLibrary>error("音频不存在");
            }

            // 更新字段
            if (title != null) {
                audioLibrary.setTitle(title);
            }
            if (description != null) {
                audioLibrary.setDescription(description);
            }
            if (audioType != null) {
                audioLibrary.setAudioType(audioType);
            }
            if (difficulty != null) {
                audioLibrary.setDifficulty(difficulty);
            }
            if (displayOrder != null) {
                audioLibrary.setDisplayOrder(displayOrder);
            }
            if (status != null) {
                audioLibrary.setStatus(status);
            }

            // 如果上传了新音频，更新音频
            if (audioFile != null && !audioFile.isEmpty()) {
                String contentType = audioFile.getContentType();
                if (contentType == null || !contentType.startsWith("audio/")) {
                    return R.<AudioLibrary>error("请上传音频文件");
                }

                String fileName = fileStorageService.storeFile(audioFile, "audio-library");
                audioLibrary.setAudioUrl("/file/download/" + fileName);
                audioLibrary.setAudioFileName(fileName);
                audioLibrary.setFileSize(audioFile.getSize());
            }

            // 更新数据库
            AudioLibrary updatedAudio = audioLibraryService.updateAudio(audioLibrary);

            logger.info("音频库更新成功: id={}", id);
            return R.<AudioLibrary>ok("音频库更新成功").data(updatedAudio);

        } catch (Exception e) {
            logger.error("更新音频库失败", e);
            return R.<AudioLibrary>error("更新音频库失败: " + e.getMessage());
        }
    }

    /**
     * 删除音频
     */
    @DeleteMapping("/audios/{id}")
    public R<Void> deleteAudio(@PathVariable Long id) {
        try {
            boolean deleted = audioLibraryService.deleteAudio(id);
            if (deleted) {
                logger.info("音频库删除成功: id={}", id);
                return R.<Void>ok("音频删除成功");
            } else {
                return R.<Void>error("音频不存在或删除失败");
            }
        } catch (Exception e) {
            logger.error("删除音频库失败", e);
            return R.<Void>error("删除音频库失败: " + e.getMessage());
        }
    }

    /**
     * 审核音频
     */
    @PostMapping("/audios/{id}/review")
    public R<Void> reviewAudio(
            @PathVariable Long id,
            @RequestParam Integer reviewStatus,
            @RequestParam(value = "reviewReason", required = false) String reviewReason,
            @RequestParam(value = "reviewer", required = false) String reviewer) {
        try {
            boolean reviewed = audioLibraryService.reviewAudio(id, reviewStatus, reviewReason, reviewer);
            if (reviewed) {
                String message = reviewStatus == 1 ? "审核通过" : "审核拒绝";
                return R.<Void>ok(message + "成功");
            } else {
                return R.<Void>error("音频不存在或审核失败");
            }
        } catch (Exception e) {
            logger.error("审核音频失败", e);
            return R.<Void>error("审核音频失败: " + e.getMessage());
        }
    }

    /**
     * 手动触发歌词识别
     */
    @PostMapping("/audios/{id}/recognize-lyrics")
    public R<Void> recognizeLyrics(@PathVariable Long id) {
        try {
            AudioLibrary audio = audioLibraryService.getAudioById(id);
            if (audio == null) {
                return R.<Void>error("音频不存在");
            }

            // 异步识别歌词
            new Thread(() -> {
                recognizeLyricsAsync(id, audio.getAudioUrl());
            }).start();

            return R.<Void>ok("歌词识别已开始，请稍后查看");
        } catch (Exception e) {
            logger.error("触发歌词识别失败", e);
            return R.<Void>error("触发歌词识别失败: " + e.getMessage());
        }
    }

    /**
     * 识别歌词（异步）
     */
    private void recognizeLyricsAsync(Long audioId, String audioUrl) {
        try {
            logger.info("开始识别歌词，音频ID: {}, URL: {}", audioId, audioUrl);
            
            // 更新状态为识别中
            AudioLibrary audio = audioLibraryService.getAudioById(audioId);
            if (audio != null) {
                logger.info("音频信息 - ID: {}, 标题: {}, 当前歌词状态: {}", 
                    audioId, audio.getTitle(), audio.getLyricsStatus());
                audio.setLyricsStatus(1); // 识别中
                audioLibraryService.updateAudio(audio);
            }

            // 调用歌词识别服务（每首音频独立识别）
            logger.info("调用歌词识别服务，音频URL: {}", audioUrl);
            String lyrics = lyricsRecognitionService.recognizeLyricsFromUrl(audioUrl);
            logger.info("歌词识别服务返回结果，音频ID: {}, 是否有歌词: {}", audioId, lyrics != null && !lyrics.isEmpty());

            // 更新歌词和状态
            audio = audioLibraryService.getAudioById(audioId);
            if (audio != null) {
                if (lyrics != null && !lyrics.isEmpty()) {
                    // 验证歌词是否有效（不是空数组）
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        com.fasterxml.jackson.databind.JsonNode lyricsNode = mapper.readTree(lyrics);
                        if (lyricsNode.isArray() && lyricsNode.size() > 0) {
                            audio.setLyrics(lyrics);
                            audio.setLyricsStatus(2); // 已识别
                            // 计算歌词行数
                            int lineCount = lyricsNode.size();
                            logger.info("✓ 歌词识别成功，音频ID: {}, 标题: {}, 歌词行数: {}, 第一行: {}", 
                                audioId, audio.getTitle(), lineCount, 
                                lyricsNode.get(0).has("text") ? lyricsNode.get(0).get("text").asText() : "N/A");
                        } else {
                            logger.warn("歌词数据为空数组，音频ID: {}, 标题: {}", audioId, audio.getTitle());
                            audio.setLyricsStatus(3); // 识别失败
                        }
                    } catch (Exception e) {
                        logger.error("解析歌词JSON失败，音频ID: {}, 标题: {}", audioId, audio.getTitle(), e);
                        audio.setLyricsStatus(3); // 识别失败
                    }
                } else {
                    audio.setLyricsStatus(3); // 识别失败
                    logger.warn("✗ 歌词识别失败（返回null或空），音频ID: {}, 标题: {}", audioId, audio.getTitle());
                }
                audioLibraryService.updateAudio(audio);
                logger.info("已更新音频歌词状态，音频ID: {}, 标题: {}, 歌词状态: {}", 
                    audioId, audio.getTitle(), audio.getLyricsStatus());
            }
        } catch (Exception e) {
            logger.error("识别歌词异常，音频ID: {}, URL: {}", audioId, audioUrl, e);
            // 更新状态为识别失败
            try {
                AudioLibrary audio = audioLibraryService.getAudioById(audioId);
                if (audio != null) {
                    audio.setLyricsStatus(3); // 识别失败
                    audioLibraryService.updateAudio(audio);
                    logger.warn("已更新音频状态为识别失败，音频ID: {}, 标题: {}", audioId, audio.getTitle());
                }
            } catch (Exception ex) {
                logger.error("更新识别失败状态异常", ex);
            }
        }
    }
}

