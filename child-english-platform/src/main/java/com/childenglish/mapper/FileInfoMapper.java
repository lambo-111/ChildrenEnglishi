package com.childenglish.mapper;

import com.childenglish.entity.FileInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FileInfoMapper {

    @Insert("INSERT INTO file_info (file_md5, file_name, original_name, file_path, file_size, file_type, mime_type, " +
            "chunked, total_chunks, chunk_size, upload_time, complete_time, status, upload_user, description) " +
            "VALUES (#{fileMd5}, #{fileName}, #{originalName}, #{filePath}, #{fileSize}, #{fileType}, #{mimeType}, " +
            "#{chunked}, #{totalChunks}, #{chunkSize}, #{uploadTime}, #{completeTime}, #{status}, #{uploadUser}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FileInfo fileInfo);

    @Update("UPDATE file_info SET file_path = #{filePath}, file_size = #{fileSize}, status = #{status}, " +
            "complete_time = #{completeTime}, description = #{description} WHERE id = #{id}")
    int update(FileInfo fileInfo);

    @Delete("DELETE FROM file_info WHERE file_md5 = #{fileMd5}")
    int deleteByFileMd5(String fileMd5);

    @Select("SELECT * FROM file_info WHERE file_md5 = #{fileMd5}")
    @Results(id = "fileInfoMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "fileMd5", column = "file_md5"),
            @Result(property = "fileName", column = "file_name"),
            @Result(property = "originalName", column = "original_name"),
            @Result(property = "filePath", column = "file_path"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "fileType", column = "file_type"),
            @Result(property = "mimeType", column = "mime_type"),
            @Result(property = "chunked", column = "chunked"),
            @Result(property = "totalChunks", column = "total_chunks"),
            @Result(property = "chunkSize", column = "chunk_size"),
            @Result(property = "uploadTime", column = "upload_time"),
            @Result(property = "completeTime", column = "complete_time"),
            @Result(property = "status", column = "status"),
            @Result(property = "uploadUser", column = "upload_user"),
            @Result(property = "description", column = "description")
    })
    FileInfo selectByFileMd5(String fileMd5);

    @Select("SELECT * FROM file_info WHERE file_name = #{fileName}")
    @ResultMap("fileInfoMap")
    FileInfo selectByFileName(String fileName);

    @Select("SELECT * FROM file_info WHERE status = #{status} ORDER BY upload_time DESC")
    @ResultMap("fileInfoMap")
    List<FileInfo> selectByStatus(Integer status);

    @Select("SELECT * FROM file_info WHERE upload_time < #{expireTime} AND status != 2")
    @ResultMap("fileInfoMap")
    List<FileInfo> selectExpiredFiles(Long expireTime);

    @Update("UPDATE file_info SET status = #{status}, complete_time = #{completeTime} WHERE file_md5 = #{fileMd5}")
    int updateStatusByFileMd5(@Param("fileMd5") String fileMd5, @Param("status") Integer status,
                              @Param("completeTime") Long completeTime);

    @Select("SELECT COUNT(*) FROM file_info WHERE file_md5 = #{fileMd5}")
    int existsByFileMd5(String fileMd5);
}