package com.childenglish.controller;

import com.childenglish.entity.Message;
import com.childenglish.entity.SysUser;
import com.childenglish.service.MessageService;
import com.childenglish.service.MessageSearchService;
import com.childenglish.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private MessageSearchService messageSearchService;

    /**
     * 发送消息
     */
    @PostMapping("/send")
    public R sendMessage(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            SysUser currentUser = messageService.getCurrentUser(httpRequest);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            Long receiverId = Long.parseLong(request.get("receiverId").toString());
            String content = (String) request.get("content");
            String messageType = request.containsKey("messageType") ? 
                    (String) request.get("messageType") : "text";
            
            // 处理附件：如果request中是对象，转换为JSON字符串；如果已经是字符串，直接使用
            String attachments = null;
            if (request.containsKey("attachments")) {
                Object attachmentsObj = request.get("attachments");
                if (attachmentsObj != null) {
                    if (attachmentsObj instanceof String) {
                        attachments = (String) attachmentsObj;
                    } else {
                        // 如果是对象，转换为JSON字符串
                        try {
                            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                            attachments = objectMapper.writeValueAsString(attachmentsObj);
                            logger.debug("附件对象已转换为JSON字符串: attachments={}", attachments);
                        } catch (Exception e) {
                            logger.error("转换附件对象为JSON失败: {}", e.getMessage(), e);
                        }
                    }
                }
            }

            // 如果内容为空但有附件，允许发送（内容可以是空字符串或"[附件]"）
            if (content == null || (content.trim().isEmpty() && (attachments == null || attachments.isEmpty()))) {
                return R.error("消息内容不能为空");
            }
            
            logger.debug("准备发送消息: senderId={}, receiverId={}, content={}, messageType={}, hasAttachments={}", 
                    currentUser.getId(), receiverId, content, messageType, 
                    attachments != null && !attachments.isEmpty());

            Message message = messageService.sendMessage(
                    currentUser.getId(), receiverId, content, messageType, attachments);

            Map<String, Object> data = new HashMap<>();
            data.put("messageId", message.getId());
            data.put("createTime", message.getCreateTime());

            return R.ok("消息发送成功").data(data);

        } catch (Exception e) {
            logger.error("发送消息失败: {}", e.getMessage(), e);
            return R.error("发送消息失败: " + e.getMessage());
        }
    }

    /**
     * 获取对话列表（获取与所有联系人的最后一条消息）
     * 老师：获取管理的班级中学生的家长
     * 家长：获取孩子的班级对应的老师
     */
    @GetMapping("/conversations")
    public R getConversations(HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            List<Map<String, Object>> conversations = messageService.getConversationList(currentUser.getId());
            
            Map<String, Object> data = new HashMap<>();
            data.put("conversations", conversations);

            return R.ok("获取对话列表成功").data(data);

        } catch (Exception e) {
            logger.error("获取对话列表失败: {}", e.getMessage(), e);
            return R.error("获取对话列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取与特定用户的聊天记录
     */
    @GetMapping("/conversation/{otherUserId}")
    public R getConversation(@PathVariable Long otherUserId, HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            List<Message> messages = messageService.getConversation(currentUser.getId(), otherUserId);
            
            // 不在获取对话时自动标记为已读
            // 标记已读应该在用户真正查看消息后进行（比如滚动到底部、停留一段时间等）
            // 前端可以调用单独的API来标记消息为已读

            // 转换为前端需要的格式
            List<Map<String, Object>> messageList = new ArrayList<>();
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            
            for (Message msg : messages) {
                Map<String, Object> msgMap = new HashMap<>();
                msgMap.put("id", msg.getId());
                msgMap.put("text", msg.getContent());
                msgMap.put("time", timeFormat.format(msg.getCreateTime()));
                msgMap.put("isOwn", msg.getSenderId().equals(currentUser.getId()));
                msgMap.put("messageType", msg.getMessageType());
                
                // 解析附件
                if (msg.getAttachments() != null && !msg.getAttachments().isEmpty()) {
                    try {
                        // 解析JSON格式的附件信息
                        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        List<Map<String, Object>> attachmentsList = objectMapper.readValue(
                                msg.getAttachments(), 
                                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
                        );
                        msgMap.put("attachments", attachmentsList);
                        logger.debug("解析附件成功: messageId={}, attachmentsCount={}", msg.getId(), attachmentsList.size());
                    } catch (Exception e) {
                        logger.warn("解析附件失败: messageId={}, error={}", msg.getId(), e.getMessage());
                        msgMap.put("attachments", new ArrayList<>());
                    }
                } else {
                    msgMap.put("attachments", new ArrayList<>());
                }

                messageList.add(msgMap);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("messages", messageList);

            return R.ok("获取聊天记录成功").data(data);

        } catch (Exception e) {
            logger.error("获取聊天记录失败: {}", e.getMessage(), e);
            return R.error("获取聊天记录失败: " + e.getMessage());
        }
    }

    /**
     * 会话内全文搜索（基于Elasticsearch，可选启用）
     */
    @GetMapping("/conversation/search/{otherUserId}")
    public R searchConversation(@PathVariable Long otherUserId,
                               @RequestParam String keyword,
                               @RequestParam(required = false) Integer page,
                               @RequestParam(required = false) Integer size,
                               HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            int safePage = page != null ? page : 1;
            int safeSize = size != null ? size : 20;

            List<Map<String, Object>> messages = messageSearchService.searchConversation(
                    currentUser.getId(), otherUserId, keyword, safePage, safeSize);

            Map<String, Object> data = new HashMap<>();
            data.put("messages", messages);

            return R.ok("搜索聊天记录成功").data(data);
        } catch (Exception e) {
            logger.error("搜索聊天记录失败: {}", e.getMessage(), e);
            return R.error("搜索聊天记录失败: " + e.getMessage());
        }
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/mark-read/{senderId}")
    public R markAsRead(@PathVariable Long senderId, HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            // 标记消息为已读（只标记对方发送给我的未读消息）
            // receiverId=currentUser.getId() 表示我是接收者
            // senderId=senderId 表示对方是发送者
            logger.debug("标记消息为已读: receiverId={}, senderId={}", currentUser.getId(), senderId);
            messageService.markAsRead(currentUser.getId(), senderId);

            return R.ok("消息已标记为已读");

        } catch (Exception e) {
            logger.error("标记消息为已读失败: {}", e.getMessage(), e);
            return R.error("标记消息为已读失败: " + e.getMessage());
        }
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    public R getUnreadCount(HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            int count = messageService.getUnreadCount(currentUser.getId());
            
            Map<String, Object> data = new HashMap<>();
            data.put("count", count);

            return R.ok("获取未读消息数量成功").data(data);

        } catch (Exception e) {
            logger.error("获取未读消息数量失败: {}", e.getMessage(), e);
            return R.error("获取未读消息数量失败: " + e.getMessage());
        }
    }

    /**
     * 获取新消息（轮询接口）
     */
    @GetMapping("/new/{otherUserId}")
    public R getNewMessages(@PathVariable Long otherUserId, 
                           @RequestParam(required = false) Long timestamp,
                           HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            Date sinceTime = timestamp != null ? new Date(timestamp) : 
                    new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000); // 默认24小时内

            List<Message> messages = messageService.getNewMessages(
                    currentUser.getId(), otherUserId, sinceTime);

            // 转换为前端需要的格式
            List<Map<String, Object>> messageList = new ArrayList<>();
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            
            for (Message msg : messages) {
                Map<String, Object> msgMap = new HashMap<>();
                msgMap.put("id", msg.getId());
                msgMap.put("text", msg.getContent());
                msgMap.put("time", timeFormat.format(msg.getCreateTime()));
                msgMap.put("isOwn", msg.getSenderId().equals(currentUser.getId()));
                msgMap.put("messageType", msg.getMessageType());
                
                if (msg.getAttachments() != null && !msg.getAttachments().isEmpty()) {
                    msgMap.put("attachments", new ArrayList<>());
                }

                messageList.add(msgMap);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("messages", messageList);
            data.put("timestamp", System.currentTimeMillis());

            return R.ok("获取新消息成功").data(data);

        } catch (Exception e) {
            logger.error("获取新消息失败: {}", e.getMessage(), e);
            return R.error("获取新消息失败: " + e.getMessage());
        }
    }

    /**
     * 搜索联系人（所有老师和家长）
     * @param keyword 搜索关键词（昵称或用户名）
     * @param userType 可选：'03'=只搜索老师, '01'=只搜索家长, null=搜索所有
     */
    @GetMapping("/search")
    public R searchContacts(@RequestParam String keyword, 
                           @RequestParam(required = false) String userType,
                           HttpServletRequest request) {
        try {
            SysUser currentUser = messageService.getCurrentUser(request);
            if (currentUser == null) {
                return R.error("用户未登录");
            }

            // 根据当前用户类型确定要搜索的用户类型
            String searchUserType = null;
            if (currentUser.getUserType().equals("01")) {
                // 家长搜索老师
                searchUserType = "03";
            } else if (currentUser.getUserType().equals("03")) {
                // 老师搜索家长
                searchUserType = "01";
            }
            // 如果指定了userType参数，使用指定的类型
            if (userType != null) {
                searchUserType = userType;
            }
            
            List<Map<String, Object>> contacts = messageService.searchContacts(keyword, searchUserType);
            
            Map<String, Object> data = new HashMap<>();
            data.put("contacts", contacts);

            return R.ok("搜索完成").data(data);

        } catch (Exception e) {
            logger.error("搜索联系人失败: {}", e.getMessage(), e);
            return R.error("搜索联系人失败: " + e.getMessage());
        }
    }
}

