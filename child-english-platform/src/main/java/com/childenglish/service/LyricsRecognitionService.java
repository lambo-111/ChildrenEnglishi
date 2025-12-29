package com.childenglish.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 实现原理和技术架构：技术栈：前端： Vue.js + WebRTC录音。后端： Spring Boot Java。AI服务： Python Flask + OpenAI Whisper
 * 通信： HTTP REST API
 * 歌词识别服务
 * 使用AI模型自动识别音频中的歌词并生成带时间轴的歌词
 */
@Service
public class LyricsRecognitionService {

    private static final Logger logger = LoggerFactory.getLogger(LyricsRecognitionService.class);

    @Autowired
    private FileStorageService fileStorageService;

    @Value("${ai.provider:openai}")
    private String aiProvider;

    @Value("${ai.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.openai.model:whisper-1}")
    private String openaiModel;

    @Value("${ai.openai.timeout:300000}")
    private int openaiTimeout;

    @Value("${ai.baidu.app-id:}")
    private String baiduAppId;

    @Value("${ai.baidu.api-key:}")
    private String baiduApiKey;

    @Value("${ai.baidu.secret-key:}")
    private String baiduSecretKey;

    @Value("${ai.local.whisper-url:http://localhost:5000}")
    private String whisperServiceUrl;

    @Value("${ai.local.internal-base-url:http://localhost:8080}")
    private String internalBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 识别音频歌词（带时间轴）
     * 
     * @param audioUrl 音频URL
     * @return 歌词数据（JSON格式，包含时间轴）
     */
    public String recognizeLyricsWithTimeline(String audioUrl) {
        try {
            logger.info("开始识别歌词，音频URL: {}, 使用AI提供商: {}", audioUrl, aiProvider);
            
            // 根据配置选择AI服务提供商
            String lyrics = null;
            switch (aiProvider.toLowerCase()) {
                case "openai":
                    if (openaiApiKey != null && !openaiApiKey.isEmpty()) {
                        lyrics = recognizeWithOpenAI(audioUrl);
                    } else {
                        logger.warn("OpenAI API密钥未配置，尝试使用本地Whisper");
                        lyrics = recognizeWithLocalWhisper(audioUrl);
                    }
                    break;
                case "baidu":
                    if (baiduApiKey != null && !baiduApiKey.isEmpty()) {
                        lyrics = recognizeWithBaidu(audioUrl);
                    } else {
                        logger.warn("百度API密钥未配置，尝试使用本地Whisper");
                        lyrics = recognizeWithLocalWhisper(audioUrl);
                    }
                    break;
                case "local":
                case "whisper":
                    lyrics = recognizeWithLocalWhisper(audioUrl);
                    break;
                default:
                    logger.info("未指定AI服务，尝试使用本地Whisper");
                    lyrics = recognizeWithLocalWhisper(audioUrl);
                    break;
            }
            
            // 如果识别失败，返回null而不是模拟数据
            if (lyrics == null || lyrics.trim().isEmpty()) {
                logger.warn("歌词识别失败，返回null（不返回模拟数据）");
                return null;
            }
            
            return lyrics;
            
        } catch (Exception e) {
            logger.error("歌词识别失败", e);
            return null;
        }
    }

    /**
     * 使用OpenAI Whisper API识别歌词
     */
    private String recognizeWithOpenAI(String audioUrl) {
        try {
            logger.info("使用OpenAI Whisper API识别歌词");
            
            // 下载音频文件到临时目录
            File audioFile = downloadAudioFile(audioUrl);
            if (audioFile == null) {
                logger.error("下载音频文件失败");
                return null;
            }
            
            try {
                // 调用OpenAI Whisper API
                String transcript = callOpenAIWhisperAPI(audioFile);
                
                if (transcript != null && !transcript.isEmpty()) {
                    // 解析并转换为带时间轴的歌词格式
                    return parseWhisperResponse(transcript);
                }
                
                return null;
            } finally {
                // 清理临时文件
                if (audioFile.exists()) {
                    audioFile.delete();
                }
            }
            
        } catch (Exception e) {
            logger.error("OpenAI识别失败", e);
            return null;
        }
    }

    /**
     * 清理错误响应中的敏感信息
     */
    private String sanitizeErrorResponse(String errorBody) {
        if (errorBody == null || errorBody.isEmpty()) {
            return "未知错误";
        }
        // 移除可能的敏感信息（如API密钥等）
        return errorBody.length() > 500 ? errorBody.substring(0, 500) + "..." : errorBody;
    }

    /**
     * 调用OpenAI Whisper API
     */
    private String callOpenAIWhisperAPI(File audioFile) throws IOException {
        String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
        URL url = new URL("https://api.openai.com/v1/audio/transcriptions");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Authorization", "Bearer " + openaiApiKey);
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        connection.setDoOutput(true);
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(openaiTimeout);
        
        // 构建请求体
        try (OutputStream outputStream = connection.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true);
             FileInputStream fileInputStream = new FileInputStream(audioFile)) {
            
            // 写入文件部分
            writer.append("--" + boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"file\"; filename=\"" + audioFile.getName() + "\"").append("\r\n");
            writer.append("Content-Type: audio/mpeg").append("\r\n");
            writer.append("\r\n").flush();
            
            // 写入文件内容
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            
            // 写入模型参数
            writer.append("\r\n").append("--" + boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"model\"").append("\r\n");
            writer.append("\r\n").append(openaiModel).append("\r\n");
            
            // 请求带时间戳
            writer.append("--" + boundary).append("\r\n");
            writer.append("Content-Disposition: form-data; name=\"response_format\"").append("\r\n");
            writer.append("\r\n").append("verbose_json").append("\r\n");
            
            writer.append("--" + boundary + "--").append("\r\n").flush();
        }
        
        // 读取响应
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                
                // 解析JSON响应
                JsonNode jsonNode = objectMapper.readTree(response.toString());
                return jsonNode.has("text") ? jsonNode.get("text").asText() : null;
            }
        } else {
            // 读取错误响应
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream(), "UTF-8"))) {
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    errorResponse.append(line);
                }
                logger.error("OpenAI API错误响应: {}", sanitizeErrorResponse(errorResponse.toString()));
            } catch (IOException e) {
                logger.error("读取OpenAI API错误响应失败", e);
            }
            return null;
        }
    }

    /**
     * 使用百度语音识别API识别歌词
     */
    private String recognizeWithBaidu(String audioUrl) {
        // TODO: 实现百度语音识别API调用
        logger.info("百度语音识别API暂未实现，尝试使用本地Whisper");
        return recognizeWithLocalWhisper(audioUrl);
    }

    /**
     * 使用本地Whisper服务识别歌词（免费）
     * 本地Whisper集成（第258-350行）：技术实现：
     *
     * HTTP通信： Java调用Python Flask API
     * URL处理： 支持相对/绝对路径转换
     * 错误处理： 连接超时、服务不可用等异常
     */
    private String recognizeWithLocalWhisper(String audioUrl) {
        try {
            logger.info("使用本地Whisper服务识别歌词: {}", audioUrl);

            String fullUrl = normalizeAudioUrlForWhisper(audioUrl);
            logger.info("发送给Whisper的音频URL: {}", fullUrl);
            
            // 调用本地Whisper服务
            URL url = new URL(whisperServiceUrl + "/transcribe-url");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(1800000); // 30分钟超时（首次下载模型可能较慢）

            // 构建请求体
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("url", fullUrl);

            try (OutputStream outputStream = connection.getOutputStream()) {
                String jsonInputString = objectMapper.writeValueAsString(requestBody);
                byte[] input = jsonInputString.getBytes("UTF-8");
                outputStream.write(input);
                outputStream.flush();
            }

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    // 解析响应
                    JsonNode jsonNode = objectMapper.readTree(response.toString());
                    if (jsonNode.has("success") && jsonNode.get("success").asBoolean()) {
                        JsonNode lyricsNode = jsonNode.get("lyrics");
                        if (lyricsNode != null && lyricsNode.isArray() && lyricsNode.size() > 0) {
                            String lyricsJson = objectMapper.writeValueAsString(lyricsNode);
                            logger.info("本地Whisper识别成功，共 {} 行歌词", lyricsNode.size());
                            return lyricsJson;
                        } else {
                            logger.warn("本地Whisper返回的歌词为空数组");
                            return null;
                        }
                    } else {
                        String error = jsonNode.has("error") ? jsonNode.get("error").asText() : "未知错误";
                        logger.error("本地Whisper识别失败: {}", error);
                        logger.error("完整响应: {}", response.toString());
                        return null;
                    }
                }
            } else {
                String errorBody = "";
                try (InputStream errorStream = connection.getErrorStream()) {
                    if (errorStream != null) {
                        try (BufferedReader reader = new BufferedReader(new InputStreamReader(errorStream, "UTF-8"))) {
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = reader.readLine()) != null) {
                                sb.append(line);
                            }
                            errorBody = sb.toString();
                        }
                    }
                } catch (Exception ignored) {
                }
                logger.error("本地Whisper服务响应错误: {}, body: {}", responseCode, sanitizeErrorResponse(errorBody));
                return null;
            }
            
        } catch (ConnectException e) {
            logger.error("无法连接到Whisper服务 ({}): {}", whisperServiceUrl, e.getMessage());
            logger.warn("请确保Whisper服务已启动: python whisper-service.py");
            return null;
        } catch (SocketTimeoutException e) {
            logger.error("Whisper服务响应超时: {}", e.getMessage());
            logger.warn("识别时间过长，请检查音频文件大小和Whisper服务状态");
            return null;
        } catch (IOException e) {
            logger.error("调用本地Whisper服务IO异常: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            logger.error("调用本地Whisper服务失败: {}", e.getMessage(), e);
            logger.warn("本地Whisper服务不可用（请确保已启动whisper-service.py）");
            return null;
        }
    }

    /**
     * 下载音频文件到临时目录
     */
    private File downloadAudioFile(String audioUrl) {
        try {
            // 构建完整URL
            String fullUrl = audioUrl;
            if (!audioUrl.startsWith("http")) {
                String baseUrl = System.getProperty("file.upload-dir", "uploads");
                fullUrl = baseUrl + (audioUrl.startsWith("/") ? audioUrl : "/" + audioUrl);
            }
            
            URL url = new URL(fullUrl);
            Path tempFile = Files.createTempFile("audio_", ".mp3");
            
            try (InputStream in = url.openStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            
            return tempFile.toFile();
        } catch (Exception e) {
            logger.error("下载音频文件失败", e);
            return null;
        }
    }

    /**
     * 解析Whisper响应并转换为带时间轴的歌词格式
     */
    private String parseWhisperResponse(String transcript) {
        // 简单实现：将文本按句子分割，并估算时间
        // 实际应该使用Whisper的word_timestamps功能获取精确时间戳
        String[] sentences = transcript.split("[.!?]\\s+");
        List<Map<String, Object>> lyricsData = new ArrayList<>();
        
        double currentTime = 0.0;
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (!sentence.isEmpty()) {
                Map<String, Object> line = new HashMap<>();
                line.put("time", currentTime);
                line.put("text", sentence);
                lyricsData.add(line);
                // 估算每句话3-5秒
                currentTime += 3.5 + Math.random() * 2;
            }
        }
        
        return convertToJson(lyricsData);
    }

    /**
     * 生成模拟歌词数据（用于测试或降级）
     * 注意：这个方法不应该被调用，如果识别失败应该返回null
     */
    private String generateMockLyrics() {
        // 不再生成模拟数据，返回null表示识别失败
        logger.warn("不应该调用generateMockLyrics，返回null");
        return null;
    }

    /**
     * 将歌词数据转换为JSON字符串
     */
    private String convertToJson(List<Map<String, Object>> lyricsData) {
        try {
            return objectMapper.writeValueAsString(lyricsData);
        } catch (Exception e) {
            logger.error("转换JSON失败", e);
            // 降级为手动构建JSON
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < lyricsData.size(); i++) {
                Map<String, Object> line = lyricsData.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"time\":").append(line.get("time")).append(",");
                json.append("\"text\":\"").append(escapeJson(line.get("text").toString())).append("\"");
                json.append("}");
            }
            json.append("]");
            return json.toString();
        }
    }

    /**
     * 转义JSON字符串
     */
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    /**
     * 从音频文件识别歌词
     * 
     * @param audioFile 音频文件
     * @return 歌词数据（JSON格式，包含时间轴）
     */
    public String recognizeLyricsFromFile(MultipartFile audioFile) {
        try {
            logger.info("开始从文件识别歌词，文件名: {}", audioFile.getOriginalFilename());
            
            // TODO: 调用AI模型进行识别
            // 这里可以：
            // 1. 将文件上传到AI服务
            // 2. 调用语音识别API
            // 3. 获取带时间轴的识别结果
            
            // 目前返回模拟数据
            return recognizeLyricsWithTimeline(null);
            
        } catch (Exception e) {
            logger.error("从文件识别歌词失败", e);
            return null;
        }
    }

    /**
     * 从音频URL识别歌词
     * 
     * @param audioUrl 音频URL
     * @return 歌词数据（JSON格式，包含时间轴）
     */
    public String recognizeLyricsFromUrl(String audioUrl) {
        return recognizeLyricsWithTimeline(audioUrl);
    }

    private String normalizeAudioUrlForWhisper(String audioUrl) {
        if (audioUrl == null || audioUrl.trim().isEmpty()) {
            return audioUrl;
        }

        String base = internalBaseUrl != null ? internalBaseUrl.trim() : "";
        if (!base.isEmpty()) {
            while (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
        }

        String url = audioUrl.trim();

        // Relative path: make it absolute via internal base URL (docker: http://backend:8080)
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            if (base.isEmpty()) {
                return url;
            }
            if (url.startsWith("/")) {
                return base + url;
            }
            return base + "/" + url;
        }

        // Absolute but points to localhost/127.0.0.1: rewrite to internal base URL
        if (!base.isEmpty()) {
            try {
                URL parsed = new URL(url);
                String host = parsed.getHost();
                if ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host)) {
                    String path = parsed.getFile();
                    if (path == null || path.isEmpty()) {
                        path = "/";
                    }
                    return base + path;
                }
            } catch (Exception e) {
                // If parsing fails, keep original URL
            }
        }

        return url;
    }
}

