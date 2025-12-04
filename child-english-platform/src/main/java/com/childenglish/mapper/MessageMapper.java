package com.childenglish.mapper;

import com.childenglish.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

@Mapper
public interface MessageMapper {

    /**
     * 插入消息
     */
    @Insert("INSERT INTO message (sender_id, receiver_id, content, message_type, attachments, read_status, create_time) " +
            "VALUES (#{senderId}, #{receiverId}, #{content}, #{messageType}, #{attachments}, #{readStatus}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Message message);

    /**
     * 根据ID查询消息
     */
    @Select("SELECT * FROM message WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "senderId", column = "sender_id"),
            @Result(property = "receiverId", column = "receiver_id"),
            @Result(property = "content", column = "content"),
            @Result(property = "messageType", column = "message_type"),
            @Result(property = "attachments", column = "attachments"),
            @Result(property = "readStatus", column = "read_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "readTime", column = "read_time")
    })
    Message findById(@Param("id") Long id);

    /**
     * 查询两个用户之间的聊天记录
     */
    @Select("SELECT * FROM message WHERE (sender_id = #{userId1} AND receiver_id = #{userId2}) " +
            "OR (sender_id = #{userId2} AND receiver_id = #{userId1}) " +
            "ORDER BY create_time ASC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "senderId", column = "sender_id"),
            @Result(property = "receiverId", column = "receiver_id"),
            @Result(property = "content", column = "content"),
            @Result(property = "messageType", column = "message_type"),
            @Result(property = "attachments", column = "attachments"),
            @Result(property = "readStatus", column = "read_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "readTime", column = "read_time")
    })
    List<Message> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * 查询用户的所有对话列表（获取每个对话的最后一条消息）
     */
    @Select("SELECT m1.* FROM message m1 " +
            "INNER JOIN ( " +
            "  SELECT CASE " +
            "    WHEN sender_id = #{userId} THEN receiver_id " +
            "    ELSE sender_id " +
            "  END AS other_user_id, " +
            "  MAX(create_time) AS max_time " +
            "  FROM message " +
            "  WHERE sender_id = #{userId} OR receiver_id = #{userId} " +
            "  GROUP BY other_user_id " +
            ") m2 ON (m1.sender_id = #{userId} AND m1.receiver_id = m2.other_user_id " +
            "         OR m1.receiver_id = #{userId} AND m1.sender_id = m2.other_user_id) " +
            "AND m1.create_time = m2.max_time " +
            "ORDER BY m1.create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "senderId", column = "sender_id"),
            @Result(property = "receiverId", column = "receiver_id"),
            @Result(property = "content", column = "content"),
            @Result(property = "messageType", column = "message_type"),
            @Result(property = "attachments", column = "attachments"),
            @Result(property = "readStatus", column = "read_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "readTime", column = "read_time")
    })
    List<Message> findConversationList(@Param("userId") Long userId);

    /**
     * 查询未读消息数量
     */
    @Select("SELECT COUNT(*) FROM message WHERE receiver_id = #{userId} AND read_status = 0")
    int countUnreadMessages(@Param("userId") Long userId);

    /**
     * 查询与特定用户的未读消息数量
     */
    @Select("SELECT COUNT(*) FROM message WHERE receiver_id = #{receiverId} AND sender_id = #{senderId} AND read_status = 0")
    int countUnreadMessagesBySender(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    /**
     * 标记消息为已读
     */
    @Update("UPDATE message SET read_status = 1, read_time = #{readTime} " +
            "WHERE receiver_id = #{receiverId} AND sender_id = #{senderId} AND read_status = 0")
    int markAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId, @Param("readTime") Date readTime);

    /**
     * 查询指定时间之后的新消息
     */
    @Select("SELECT * FROM message WHERE ((sender_id = #{userId1} AND receiver_id = #{userId2}) " +
            "OR (sender_id = #{userId2} AND receiver_id = #{userId1})) " +
            "AND create_time > #{sinceTime} ORDER BY create_time ASC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "senderId", column = "sender_id"),
            @Result(property = "receiverId", column = "receiver_id"),
            @Result(property = "content", column = "content"),
            @Result(property = "messageType", column = "message_type"),
            @Result(property = "attachments", column = "attachments"),
            @Result(property = "readStatus", column = "read_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "readTime", column = "read_time")
    })
    List<Message> findNewMessages(@Param("userId1") Long userId1, @Param("userId2") Long userId2, @Param("sinceTime") Date sinceTime);
}

