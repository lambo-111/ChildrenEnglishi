package com.childenglish.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.*;

/**
 * AI聊天服务 - 用于老师和家长联系功能的智能回复建议
 * 支持通义千问API和DeepSeek API
 */
@Service
public class ChatService {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Value("${ai.chat.provider:qwen}")
    private String provider;
    
    // 通义千问配置
    @Value("${ai.chat.qwen.api-key:}")
    private String qwenApiKey;
    
    @Value("${ai.chat.qwen.api-url:}")
    private String qwenApiUrl;
    
    @Value("${ai.chat.qwen.model:qwen-turbo}")
    private String qwenModel;
    
    @Value("${ai.chat.qwen.max-tokens:2000}")
    private int qwenMaxTokens;
    
    @Value("${ai.chat.qwen.temperature:0.7}")
    private double qwenTemperature;
    
    // DeepSeek配置
    @Value("${ai.chat.deepseek.api-key:}")
    private String deepseekApiKey;
    
    @Value("${ai.chat.deepseek.api-url:}")
    private String deepseekApiUrl;
    
    @Value("${ai.chat.deepseek.model:deepseek-chat}")
    private String deepseekModel;
    
    @Value("${ai.chat.deepseek.max-tokens:2000}")
    private int deepseekMaxTokens;
    
    @Value("${ai.chat.deepseek.temperature:0.7}")
    private double deepseekTemperature;
    
    /**
     * 生成智能回复建议
     * @param userMessage 用户消息
     * @param chatHistory 聊天历史（可选）
     * @param role 角色（teacher/parent）
     * @return AI生成的回复建议
     */
    public String generateReply(String userMessage, String chatHistory, String role) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            logger.warn("用户消息为空，无法生成回复");
            return null;
        }
        
        try {
            switch (provider.toLowerCase()) {
                case "qwen":
                    return generateReplyWithQwen(userMessage, chatHistory, role);
                case "deepseek":
                    return generateReplyWithDeepSeek(userMessage, chatHistory, role);
                default:
                    logger.warn("未知的AI提供商: {}, 使用通义千问", provider);
                    return generateReplyWithQwen(userMessage, chatHistory, role);
            }
        } catch (Exception e) {
            logger.error("生成AI回复失败", e);
            return null;
        }
    }
    
    /**
     * 使用通义千问API生成回复
     */
    private String generateReplyWithQwen(String userMessage, String chatHistory, String role) {
        if (qwenApiKey == null || qwenApiKey.isEmpty()) {
            logger.warn("通义千问API Key未配置，无法生成AI回复");
            return null;
        }
        
        try {
            // 构建系统提示词
            String systemPrompt = buildSystemPrompt(role);
            String prompt = buildPrompt(systemPrompt, userMessage, chatHistory);
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", qwenModel);
            
            Map<String, Object> input = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 创建system消息
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);
            
            // 创建user消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            input.put("messages", messages);
            requestBody.put("input", input);
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("max_tokens", qwenMaxTokens);
            parameters.put("temperature", qwenTemperature);
            requestBody.put("parameters", parameters);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            
            Request request = new Request.Builder()
                .url(qwenApiUrl)
                .post(RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8")))
                .addHeader("Authorization", "Bearer " + qwenApiKey)
                .addHeader("Content-Type", "application/json")
                .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    logger.error("通义千问API调用失败: {} - {}", response.code(), sanitizeErrorResponse(errorBody));
                    return null;
                }
                
                String responseBody = response.body().string();
                Map<String, Object> result = objectMapper.readValue(responseBody, Map.class);
                
                // 解析响应
                Map<String, Object> output = (Map<String, Object>) result.get("output");
                if (output != null) {
                    List<Map<String, Object>> choices = (List<Map<String, Object>>) output.get("choices");
                    if (choices != null && !choices.isEmpty()) {
                        Map<String, Object> choice = choices.get(0);
                        Map<String, Object> message = (Map<String, Object>) choice.get("message");
                        String content = (String) message.get("content");
                        logger.info("成功生成AI回复，长度: {}", content != null ? content.length() : 0);
                        return content;
                    }
                }
                
                logger.warn("通义千问API响应格式异常: {}", responseBody);
                return null;
            }
            
        } catch (SocketTimeoutException e) {
            logger.warn("通义千问API请求超时", e);
            return null; // 实现降级策略
        } catch (ConnectException e) {
            logger.error("无法连接到通义千问服务", e);
            return null; // 实现故障转移
        } catch (IOException e) {
            logger.error("通义千问API调用IO异常", e);
            return null;
        } catch (Exception e) {
            logger.error("调用通义千问API失败", e);
            return null;
        }
    }
    
    /**
     * 使用DeepSeek API生成回复
     */
    private String generateReplyWithDeepSeek(String userMessage, String chatHistory, String role) {
        if (deepseekApiKey == null || deepseekApiKey.isEmpty()) {
            logger.warn("DeepSeek API Key未配置，无法生成AI回复");
            return null;
        }
        
        try {
            String systemPrompt = buildSystemPrompt(role);
            String prompt = buildPrompt(systemPrompt, userMessage, chatHistory);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepseekModel);
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 创建system消息
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);
            
            // 创建user消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", deepseekMaxTokens);
            requestBody.put("temperature", deepseekTemperature);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            
            Request request = new Request.Builder()
                .url(deepseekApiUrl)
                .post(RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8")))
                .addHeader("Authorization", "Bearer " + deepseekApiKey)
                .addHeader("Content-Type", "application/json")
                .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    logger.error("DeepSeek API调用失败: {} - {}", response.code(), sanitizeErrorResponse(errorBody));
                    return null;
                }
                
                String responseBody = response.body().string();
                Map<String, Object> result = objectMapper.readValue(responseBody, Map.class);
                
                List<Map<String, Object>> choices = (List<Map<String, Object>>) result.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    String content = (String) message.get("content");
                    logger.info("成功生成AI回复，长度: {}", content != null ? content.length() : 0);
                    return content;
                }
                
                return null;
            }
            
        } catch (SocketTimeoutException e) {
            logger.warn("DeepSeek API请求超时", e);
            return null; // 实现降级策略
        } catch (ConnectException e) {
            logger.error("无法连接到DeepSeek服务", e);
            return null; // 实现故障转移
        } catch (IOException e) {
            logger.error("DeepSeek API调用IO异常", e);
            return null;
        } catch (Exception e) {
            logger.error("调用DeepSeek API失败", e);
            return null;
        }
    }
    
    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(String role) {
        if ("teacher".equals(role)) {
            return "你是一位专业的英语老师，负责与家长沟通孩子的学习情况。回复要专业、友好、简洁，重点突出孩子的学习进步和需要改进的地方。回复要控制在50字以内，语言自然流畅。";
        } else if ("parent".equals(role)) {
            return "你是一位关心孩子学习的家长，与老师沟通时要礼貌、尊重，重点询问孩子的学习情况和需要配合的事项。回复要控制在50字以内，语言自然友好。";
        } else {
            return "你是一位友好的助手，帮助用户进行沟通。回复要简洁、友好、专业，控制在50字以内。";
        }
    }
    
    /**
     * 构建用户提示词
     */
    private String buildPrompt(String systemPrompt, String userMessage, String chatHistory) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下对话，生成一条合适的回复建议（要自然、友好、简洁，50字以内）：\n\n");
        
        if (chatHistory != null && !chatHistory.trim().isEmpty()) {
            prompt.append("对话历史：\n").append(chatHistory).append("\n\n");
        }
        
        prompt.append("最新消息：").append(userMessage).append("\n\n");
        prompt.append("请生成回复：");
        
        return prompt.toString();
    }
    
    /**
     * 清理错误响应中的敏感信息
     */
    private String sanitizeErrorResponse(String errorBody) {
        if (errorBody == null || errorBody.isEmpty()) {
            return "未知错误";
        }
        // 移除可能的敏感信息（如API密钥、完整URL等）
        // 这里可以根据需要添加更多的清理逻辑
        return errorBody.length() > 500 ? errorBody.substring(0, 500) + "..." : errorBody;
    }
}

