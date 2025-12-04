package com.childenglish.mapper;

import com.childenglish.entity.AudioLibrary;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AudioLibraryMapper {

    @Select("SELECT * FROM audio_library WHERE review_status = 1 AND status = 1 ORDER BY display_order ASC, id ASC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "audioUrl", column = "audio_url"),
            @Result(property = "audioFileName", column = "audio_file_name"),
            @Result(property = "audioType", column = "audio_type"),
            @Result(property = "difficulty", column = "difficulty"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "reviewStatus", column = "review_status"),
            @Result(property = "reviewReason", column = "review_reason"),
            @Result(property = "reviewer", column = "reviewer"),
            @Result(property = "reviewTime", column = "review_time"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "lyrics", column = "lyrics"),
            @Result(property = "lyricsStatus", column = "lyrics_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<AudioLibrary> findAllApproved();

    @Select("SELECT * FROM audio_library ORDER BY create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "audioUrl", column = "audio_url"),
            @Result(property = "audioFileName", column = "audio_file_name"),
            @Result(property = "audioType", column = "audio_type"),
            @Result(property = "difficulty", column = "difficulty"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "reviewStatus", column = "review_status"),
            @Result(property = "reviewReason", column = "review_reason"),
            @Result(property = "reviewer", column = "reviewer"),
            @Result(property = "reviewTime", column = "review_time"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "lyrics", column = "lyrics"),
            @Result(property = "lyricsStatus", column = "lyrics_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<AudioLibrary> findAll();

    @Select("SELECT * FROM audio_library WHERE review_status = 0 ORDER BY create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "audioUrl", column = "audio_url"),
            @Result(property = "audioFileName", column = "audio_file_name"),
            @Result(property = "audioType", column = "audio_type"),
            @Result(property = "difficulty", column = "difficulty"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "reviewStatus", column = "review_status"),
            @Result(property = "reviewReason", column = "review_reason"),
            @Result(property = "reviewer", column = "reviewer"),
            @Result(property = "reviewTime", column = "review_time"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "lyrics", column = "lyrics"),
            @Result(property = "lyricsStatus", column = "lyrics_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<AudioLibrary> findPendingReview();

    @Select("SELECT * FROM audio_library WHERE upload_user = #{uploadUser} ORDER BY create_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "audioUrl", column = "audio_url"),
            @Result(property = "audioFileName", column = "audio_file_name"),
            @Result(property = "audioType", column = "audio_type"),
            @Result(property = "difficulty", column = "difficulty"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "reviewStatus", column = "review_status"),
            @Result(property = "reviewReason", column = "review_reason"),
            @Result(property = "reviewer", column = "reviewer"),
            @Result(property = "reviewTime", column = "review_time"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "lyrics", column = "lyrics"),
            @Result(property = "lyricsStatus", column = "lyrics_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<AudioLibrary> findByUploadUser(@Param("uploadUser") String uploadUser);

    @Select("SELECT * FROM audio_library WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "audioUrl", column = "audio_url"),
            @Result(property = "audioFileName", column = "audio_file_name"),
            @Result(property = "audioType", column = "audio_type"),
            @Result(property = "difficulty", column = "difficulty"),
            @Result(property = "duration", column = "duration"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "reviewStatus", column = "review_status"),
            @Result(property = "reviewReason", column = "review_reason"),
            @Result(property = "reviewer", column = "reviewer"),
            @Result(property = "reviewTime", column = "review_time"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "lyrics", column = "lyrics"),
            @Result(property = "lyricsStatus", column = "lyrics_status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    AudioLibrary findById(@Param("id") Long id);

    @Insert("INSERT INTO audio_library (title, description, audio_url, audio_file_name, audio_type, difficulty, " +
            "duration, file_size, upload_user, review_status, display_order, status, lyrics_status) " +
            "VALUES (#{title}, #{description}, #{audioUrl}, #{audioFileName}, #{audioType}, #{difficulty}, " +
            "#{duration}, #{fileSize}, #{uploadUser}, #{reviewStatus}, #{displayOrder}, #{status}, #{lyricsStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AudioLibrary audioLibrary);

    @Update("UPDATE audio_library SET title = #{title}, description = #{description}, audio_url = #{audioUrl}, " +
            "audio_file_name = #{audioFileName}, audio_type = #{audioType}, difficulty = #{difficulty}, " +
            "duration = #{duration}, file_size = #{fileSize}, display_order = #{displayOrder}, status = #{status}, " +
            "lyrics = #{lyrics}, lyrics_status = #{lyricsStatus} WHERE id = #{id}")
    int update(AudioLibrary audioLibrary);

    @Update("UPDATE audio_library SET review_status = #{reviewStatus}, review_reason = #{reviewReason}, " +
            "reviewer = #{reviewer}, review_time = #{reviewTime} WHERE id = #{id}")
    int updateReviewStatus(@Param("id") Long id, @Param("reviewStatus") Integer reviewStatus,
                          @Param("reviewReason") String reviewReason, @Param("reviewer") String reviewer,
                          @Param("reviewTime") java.time.LocalDateTime reviewTime);

    @Delete("DELETE FROM audio_library WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}

