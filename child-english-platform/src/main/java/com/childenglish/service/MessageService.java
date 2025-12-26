package com.childenglish.service;

import com.childenglish.entity.Message;
import com.childenglish.entity.ParentChildRelation;
import com.childenglish.entity.SysClass;
import com.childenglish.entity.SysStudentClass;
import com.childenglish.entity.SysUser;
import com.childenglish.mapper.MessageMapper;
import com.childenglish.mapper.ParentChildRelationMapper;
import com.childenglish.mapper.SysClassMapper;
import com.childenglish.mapper.SysStudentClassMapper;
import com.childenglish.mapper.SysUserMapper;
import com.childenglish.utils.JwtUtil;
import com.childenglish.utils.DataEncryptionUtils;
import com.childenglish.service.OnlineUserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Service
public class MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysClassMapper sysClassMapper;

    @Autowired
    private SysStudentClassMapper sysStudentClassMapper;

    @Autowired
    private ParentChildRelationMapper parentChildRelationMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private OnlineUserService onlineUserService;

    @Autowired
    private MessageSearchService messageSearchService;

    /**
     * 发送消息
     */
    public Message sendMessage(Long senderId, Long receiverId, String content, String messageType, String attachments) {
        try {
            logger.debug("准备保存消息到数据库: senderId={}, receiverId={}, content={}, messageType={}", 
                    senderId, receiverId, content, messageType);
            
            Message message = new Message(senderId, receiverId, content);
            if (messageType != null) {
                message.setMessageType(messageType);
            }
            if (attachments != null && !attachments.trim().isEmpty()) {
                // 检查附件数据长度，避免超过数据库TEXT列限制（65535字节）
                // MySQL TEXT类型最大65535字节，但JSON字符串可能包含转义字符，所以限制在60000字节以内
                int maxLength = 60000;
                if (attachments.length() > maxLength) {
                    logger.warn("⚠️ 附件数据过长: {} 字节，超过限制 {} 字节，将截断", attachments.length(), maxLength);
                    // 尝试解析JSON并移除可能的大字段（如preview）
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        java.util.List<java.util.Map<String, Object>> attList = mapper.readValue(attachments, 
                            mapper.getTypeFactory().constructCollectionType(java.util.List.class, java.util.Map.class));
                        // 移除preview字段
                        for (java.util.Map<String, Object> att : attList) {
                            att.remove("preview");
                        }
                        attachments = mapper.writeValueAsString(attList);
                        logger.debug("✅ 已移除preview字段，附件数据长度: {} 字节", attachments.length());
                    } catch (Exception e) {
                        logger.error("❌ 处理附件数据失败，将截断: {}", e.getMessage());
                        attachments = attachments.substring(0, maxLength);
                    }
                }
                message.setAttachments(attachments);
                logger.debug("消息包含附件: 长度={} 字节", attachments.length());
            } else {
                logger.debug("消息不包含附件");
            }
            
            // 确保 createTime 已设置
            if (message.getCreateTime() == null) {
                message.setCreateTime(new Date());
            }
            
            // 确保 readStatus 默认为 0（未读）
            if (message.getReadStatus() == null) {
                message.setReadStatus(0);
            }
            
            logger.debug("消息对象详情: messageId={}, senderId={}, receiverId={}, content={}, messageType={}, hasAttachments={}", 
                    message.getId(), message.getSenderId(), message.getReceiverId(), 
                    message.getContent(), message.getMessageType(), 
                    message.getAttachments() != null && !message.getAttachments().isEmpty());
            
            // 插入消息到数据库
            int insertResult = messageMapper.insert(message);
            logger.debug("数据库插入结果: insertResult={}, messageId={}", insertResult, message.getId());

            // Best-effort: index to Elasticsearch (failure should not block normal flow)
            try {
                messageSearchService.indexMessage(message);
            } catch (Exception e) {
                logger.warn("Index message to ES failed (ignored): messageId={}, error={}", message.getId(), e.getMessage());
            }
            
            // 验证消息是否真的保存到数据库
            if (message.getId() != null && message.getId() > 0) {
                Message savedMessage = messageMapper.findById(message.getId());
                if (savedMessage != null) {
                    logger.debug("✅ 消息已成功保存到数据库: messageId={}, senderId={}, receiverId={}, content={}, messageType={}, hasAttachments={}, createTime={}", 
                            savedMessage.getId(), savedMessage.getSenderId(), savedMessage.getReceiverId(), 
                            savedMessage.getContent(), savedMessage.getMessageType(),
                            savedMessage.getAttachments() != null && !savedMessage.getAttachments().isEmpty(),
                            savedMessage.getCreateTime());
                    // 如果包含附件，记录附件信息
                    if (savedMessage.getAttachments() != null && !savedMessage.getAttachments().isEmpty()) {
                        logger.debug("✅ 消息附件信息: messageId={}, attachments={}", 
                                savedMessage.getId(), savedMessage.getAttachments());
                    }
                } else {
                    logger.error("❌ 消息插入返回了ID，但数据库中找不到该消息: messageId={}", message.getId());
                }
            } else {
                logger.error("❌ 消息插入失败: insertResult={}, 未获取到messageId", insertResult);
            }
            
            return message;
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            logger.error("保存消息到数据库失败: 数据完整性异常, senderId={}, receiverId={}, error={}", 
                    senderId, receiverId, e.getMessage(), e);
            throw new RuntimeException("保存消息失败: 数据验证错误", e);
        } catch (org.springframework.dao.DataAccessException e) {
            logger.error("保存消息到数据库失败: 数据库访问异常, senderId={}, receiverId={}, error={}", 
                    senderId, receiverId, e.getMessage(), e);
            throw new RuntimeException("保存消息失败，请稍后重试", e);
        } catch (Exception e) {
            logger.error("保存消息到数据库失败: senderId={}, receiverId={}, content={}, error={}", 
                    senderId, receiverId, content, e.getMessage(), e);
            throw new RuntimeException("保存消息到数据库失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取两个用户之间的聊天记录
     */
    public List<Message> getConversation(Long userId1, Long userId2) {
        return messageMapper.findConversation(userId1, userId2);
    }

    /**
     * 获取用户的对话列表（包含最后一条消息）
     * 根据用户类型获取对应的联系人：
     * - 老师：获取管理的班级中学生的家长
     * - 家长：获取孩子的班级对应的老师
     */
    public List<Map<String, Object>> getConversationList(Long userId) {
        SysUser currentUser = sysUserMapper.findById(userId);
        if (currentUser == null) {
            logger.warn("用户不存在: userId={}", userId);
            return new ArrayList<>();
        }

        logger.debug("开始获取对话列表: userId={}, username={}, userType={}", 
                userId, currentUser.getUsername(), currentUser.getUserType());

        Set<Long> contactIds = new HashSet<>();
        Map<Long, String> childNameMap = new HashMap<>(); // 联系人ID -> 孩子名字

        // 根据用户类型获取联系人
        if ("03".equals(currentUser.getUserType())) {
            // 老师：获取管理的班级中学生的家长
            logger.debug("用户是老师，查询管理的班级");
            List<SysClass> classes = sysClassMapper.findByTeacherId(userId);
            logger.debug("老师管理的班级数量: {}", classes.size());
            
            for (SysClass cls : classes) {
                logger.debug("处理班级: classId={}, className={}", cls.getClassId(), cls.getClassName());
                List<SysStudentClass> studentClasses = sysStudentClassMapper.findByClassId(cls.getClassId());
                logger.debug("班级中的学生数量: {}", studentClasses.size());
                
                for (SysStudentClass studentClass : studentClasses) {
                    Long studentId = studentClass.getStudentId();
                    SysUser student = sysUserMapper.findById(studentId);
                    if (student != null) {
                        // 获取该学生的家长
                        List<ParentChildRelation> relations = parentChildRelationMapper.findByChildId(studentId);
                        logger.debug("学生 {} 的家长数量: {}", student.getUsername(), relations.size());
                        
                        for (ParentChildRelation relation : relations) {
                            Long parentId = relation.getParentId();
                            contactIds.add(parentId);
                            childNameMap.put(parentId, student.getNickname());
                            logger.debug("添加家长联系人: parentId={}, childName={}", parentId, student.getNickname());
                        }
                    }
                }
            }
        } else if ("01".equals(currentUser.getUserType())) {
            // 家长：获取孩子的班级对应的老师
            logger.debug("用户是家长，查询孩子的班级");
            List<Long> childIds = parentChildRelationMapper.selectChildIdsByParentId(userId);
            logger.debug("家长的孩子数量: {}", childIds.size());
            
            for (Long childId : childIds) {
                logger.debug("处理孩子: childId={}", childId);
                List<SysStudentClass> studentClasses = sysStudentClassMapper.findByStudentId(childId);
                logger.debug("孩子所在的班级数量: {}", studentClasses.size());
                
                for (SysStudentClass studentClass : studentClasses) {
                    SysClass cls = sysClassMapper.findById(studentClass.getClassId());
                    if (cls != null && cls.getTeacherId() != null) {
                        contactIds.add(cls.getTeacherId());
                        SysUser child = sysUserMapper.findById(childId);
                        if (child != null) {
                            childNameMap.put(cls.getTeacherId(), child.getNickname());
                            logger.debug("添加老师联系人: teacherId={}, childName={}", cls.getTeacherId(), child.getNickname());
                        }
                    }
                }
            }
        } else {
            logger.warn("用户类型不支持获取对话列表: userType={}", currentUser.getUserType());
        }

        logger.debug("找到的联系人数量: {}", contactIds.size());
        
        // 获取有消息记录的联系人（即使没有关系）
        Set<Long> messageContactIds = new HashSet<>();
        List<Message> allConversations = messageMapper.findConversationList(userId);
        for (Message msg : allConversations) {
            Long otherUserId = msg.getSenderId().equals(userId) ? msg.getReceiverId() : msg.getSenderId();
            messageContactIds.add(otherUserId);
        }
        logger.debug("有消息记录的联系人数量: {}", messageContactIds.size());
        
        // 合并有关系的联系人和有消息记录的联系人
        Set<Long> allContactIds = new HashSet<>(contactIds);
        allContactIds.addAll(messageContactIds);
        logger.debug("合并后的联系人总数: {}", allContactIds.size());

        // 获取每个联系人的最后一条消息和未读数量
        List<Map<String, Object>> result = new ArrayList<>();
        for (Long contactId : allContactIds) {
            SysUser contact = sysUserMapper.findById(contactId);
            if (contact == null) {
                logger.warn("联系人不存在: contactId={}", contactId);
                continue;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("id", contactId);
            item.put("name", contact.getNickname());
            item.put("username", contact.getUsername());
            item.put("userType", contact.getUserType());
            item.put("childName", childNameMap.get(contactId)); // 孩子名字
            
            // 标记是否有关系（通过班级关系建立的）
            boolean isRelated = contactIds.contains(contactId);
            item.put("isRelated", isRelated);
            
            // 添加电话、邮箱和在线时间（解密后返回）
            try {
                if (contact.getPhone() != null && !contact.getPhone().isEmpty()) {
                    String phone = DataEncryptionUtils.decryptSensitiveField(contact.getPhone());
                    item.put("phone", phone);
                } else {
                    item.put("phone", null);
                }
            } catch (Exception e) {
                item.put("phone", contact.getPhone()); // 如果解密失败，使用原值
            }
            
            try {
                if (contact.getEmail() != null && !contact.getEmail().isEmpty()) {
                    String email = DataEncryptionUtils.decryptSensitiveField(contact.getEmail());
                    item.put("email", email);
                } else {
                    item.put("email", null);
                }
            } catch (Exception e) {
                item.put("email", contact.getEmail()); // 如果解密失败，使用原值
            }
            
            // 根据用户类型设置默认在线时间
            String defaultOnlineTime = "03".equals(contact.getUserType()) ? "9:00-18:00" : "19:00-22:00";
            item.put("onlineTime", contact.getOnlineTime() != null ? contact.getOnlineTime() : defaultOnlineTime);

            // 获取最后一条消息
            List<Message> messages = messageMapper.findConversation(userId, contactId);
            if (!messages.isEmpty()) {
                Message lastMessage = messages.get(messages.size() - 1);
                item.put("lastMessage", lastMessage.getContent());
                item.put("lastTime", formatTime(lastMessage.getCreateTime()));
            } else {
                item.put("lastMessage", "");
                item.put("lastTime", "");
            }

            item.put("unreadCount", messageMapper.countUnreadMessagesBySender(userId, contactId));

            // 检查在线状态
            int sessionCount = onlineUserService.getUserSessionCount(contactId);
            item.put("isOnline", sessionCount > 0);

            // 生成头像URL（使用占位符）
            item.put("avatar", "https://via.placeholder.com/50/667eea/FFFFFF?text=" +
                    (contact.getNickname() != null && !contact.getNickname().isEmpty() ?
                            contact.getNickname().substring(0, 1) : "U"));

            result.add(item);
            logger.debug("添加联系人到结果: contactId={}, name={}", contactId, contact.getNickname());
        }

        // 按最后消息时间排序
        result.sort((a, b) -> {
            String timeA = (String) a.get("lastTime");
            String timeB = (String) b.get("lastTime");
            if (timeA == null || timeA.isEmpty()) return 1;
            if (timeB == null || timeB.isEmpty()) return -1;
            return timeB.compareTo(timeA);
        });

        logger.debug("返回对话列表，共 {} 个联系人", result.size());
        return result;
    }

    /**
     * 标记消息为已读
     */
    public void markAsRead(Long receiverId, Long senderId) {
        Date readTime = new Date();
        int updatedCount = messageMapper.markAsRead(receiverId, senderId, readTime);
        logger.debug("消息已标记为已读: receiverId={}, senderId={}, readTime={}, updatedCount={}", 
                receiverId, senderId, readTime, updatedCount);
    }

    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(Long userId) {
        return messageMapper.countUnreadMessages(userId);
    }

    /**
     * 获取与特定用户的未读消息数量
     */
    public int getUnreadCountBySender(Long receiverId, Long senderId) {
        return messageMapper.countUnreadMessagesBySender(receiverId, senderId);
    }

    /**
     * 获取新消息（指定时间之后）
     */
    public List<Message> getNewMessages(Long userId1, Long userId2, Date sinceTime) {
        return messageMapper.findNewMessages(userId1, userId2, sinceTime);
    }
    
    /**
     * 搜索联系人（所有老师和家长）
     * @param keyword 搜索关键词
     * @param searchUserType 要搜索的用户类型：'03'=老师, '01'=家长, null=全部
     * @return 联系人列表，包含备注信息
     */
    public List<Map<String, Object>> searchContacts(String keyword, String searchUserType) {
        logger.debug("搜索联系人: keyword={}, searchUserType={}", keyword, searchUserType);
        
        // 确定要搜索的用户类型
        List<String> userTypes = new ArrayList<>();
        if (searchUserType != null) {
            userTypes.add(searchUserType);
        } else {
            // 搜索所有老师和家长
            userTypes.add("01"); // 家长
            userTypes.add("03"); // 老师
        }
        
        // 搜索用户
        List<SysUser> users = sysUserMapper.searchByKeywordAndUserTypes(keyword, userTypes);
        logger.debug("搜索到 {} 个用户", users.size());
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("name", user.getNickname());
            item.put("username", user.getUsername());
            item.put("userType", user.getUserType());
            
            // 生成备注信息
            String remark = "";
            if ("03".equals(user.getUserType())) {
                // 老师：备注班级
                List<SysClass> classes = sysClassMapper.findByTeacherId(user.getId());
                if (classes != null && !classes.isEmpty()) {
                    List<String> classNames = new ArrayList<>();
                    for (SysClass cls : classes) {
                        classNames.add(cls.getClassName());
                    }
                    remark = String.join("、", classNames);
                } else {
                    remark = "暂无班级";
                }
            } else if ("01".equals(user.getUserType())) {
                // 家长：备注学生和学生班级
                List<Long> childIds = parentChildRelationMapper.selectChildIdsByParentId(user.getId());
                if (childIds != null && !childIds.isEmpty()) {
                    List<String> childInfoList = new ArrayList<>();
                    for (Long childId : childIds) {
                        SysUser child = sysUserMapper.findById(childId);
                        if (child != null) {
                            String childName = child.getNickname();
                            // 获取学生所在的班级
                            List<SysStudentClass> studentClasses = sysStudentClassMapper.findByStudentId(childId);
                            if (studentClasses != null && !studentClasses.isEmpty()) {
                                List<String> classNames = new ArrayList<>();
                                for (SysStudentClass sc : studentClasses) {
                                    SysClass cls = sysClassMapper.findById(sc.getClassId());
                                    if (cls != null) {
                                        classNames.add(cls.getClassName());
                                    }
                                }
                                if (!classNames.isEmpty()) {
                                    childName += "(" + String.join("、", classNames) + ")";
                                }
                            }
                            childInfoList.add(childName);
                        }
                    }
                    if (!childInfoList.isEmpty()) {
                        remark = String.join("、", childInfoList);
                    } else {
                        remark = "暂无学生";
                    }
                } else {
                    remark = "暂无学生";
                }
            }
            item.put("remark", remark);
            
            // 检查在线状态
            int sessionCount = onlineUserService.getUserSessionCount(user.getId());
            item.put("isOnline", sessionCount > 0);
            
            result.add(item);
        }
        
        logger.debug("返回搜索结果，共 {} 个联系人", result.size());
        return result;
    }

    /**
     * 格式化时间显示
     */
    private String formatTime(Date date) {
        if (date == null) {
            return "";
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        Calendar now = Calendar.getInstance();
        
        long diff = now.getTimeInMillis() - calendar.getTimeInMillis();
        long days = diff / (24 * 60 * 60 * 1000);
        
        if (days == 0) {
            // 今天，显示时间
            return String.format("%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));
        } else if (days == 1) {
            return "昨天";
        } else if (days < 7) {
            return days + "天前";
        } else {
            return String.format("%d-%02d-%02d", calendar.get(Calendar.YEAR), 
                    calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        }
    }

    /**
     * 获取当前登录用户（从Shiro Subject）
     */
    public SysUser getCurrentUser() {
        try {
            Subject subject = SecurityUtils.getSubject();
            if (subject.isAuthenticated()) {
                return (SysUser) subject.getPrincipal();
            }
        } catch (Exception e) {
            logger.warn("获取当前用户失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 从HTTP请求中获取当前登录用户（支持JWT Token）
     */
    public SysUser getCurrentUser(HttpServletRequest request) {
        // 首先尝试从请求头获取JWT Token
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7); // 移除 "Bearer " 前缀
                
                // 验证token
                if (jwtUtil.validateToken(token)) {
                    // 从token中获取用户ID
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    if (userId != null) {
                        // 从数据库查询用户信息
                        SysUser user = sysUserMapper.findById(userId);
                        if (user != null) {
                            logger.debug("从JWT Token获取用户成功: userId={}, username={}", userId, user.getUsername());
                            return user;
                        }
                    }
                }
            } catch (Exception e) {
                logger.warn("从JWT Token获取用户失败: {}", e.getMessage());
            }
        }
        
        // 如果JWT Token方式失败，尝试从Shiro Subject获取（向后兼容）
        return getCurrentUser();
    }
}

