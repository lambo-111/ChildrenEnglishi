package com.childenglish.mapper;

import com.childenglish.entity.FeedbackMessage;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

@Mapper
public interface FeedbackMessageMapper {

    @Insert("INSERT INTO feedback_message (user_id, title, content, status, create_time) VALUES (#{userId}, #{title}, #{content}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FeedbackMessage message);

    @Select("SELECT fm.*, u.user_name AS userName, u.nick_name AS userNickname " +
            "FROM feedback_message fm " +
            "LEFT JOIN sys_user u ON fm.user_id = u.user_id " +
            "ORDER BY fm.create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "content", column = "content"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "replyContent", column = "reply_content"),
            @Result(property = "replier", column = "replier"),
            @Result(property = "replyTime", column = "reply_time"),
            @Result(property = "userName", column = "userName"),
            @Result(property = "userNickname", column = "userNickname")
    })
    List<FeedbackMessage> findAll();

    @Select("SELECT * FROM feedback_message WHERE user_id = #{userId} ORDER BY create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "content", column = "content"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "replyContent", column = "reply_content"),
            @Result(property = "replier", column = "replier"),
            @Result(property = "replyTime", column = "reply_time")
    })
    List<FeedbackMessage> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM feedback_message WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "content", column = "content"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "replyContent", column = "reply_content"),
            @Result(property = "replier", column = "replier"),
            @Result(property = "replyTime", column = "reply_time")
    })
    FeedbackMessage findById(@Param("id") Long id);

    @Select("SELECT * FROM feedback_message WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT 1")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "content", column = "content"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "replyContent", column = "reply_content"),
            @Result(property = "replier", column = "replier"),
            @Result(property = "replyTime", column = "reply_time")
    })
    FeedbackMessage findLatestByUserId(@Param("userId") Long userId);

    @Update("UPDATE feedback_message SET reply_content = #{replyContent}, replier = #{replier}, reply_time = #{replyTime}, status = 1 WHERE id = #{id}")
    int updateReply(@Param("id") Long id, @Param("replyContent") String replyContent, @Param("replier") String replier, @Param("replyTime") Date replyTime);
}
