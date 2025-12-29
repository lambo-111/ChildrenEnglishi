package com.childenglish.mapper;

import com.childenglish.entity.CarouselSlide;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CarouselSlideMapper {

    @Select("SELECT * FROM carousel_slide WHERE status = 1 ORDER BY display_order ASC, id ASC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "subtitle", column = "subtitle"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "imageFileName", column = "image_file_name"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<CarouselSlide> findAllEnabled();

    @Select("SELECT * FROM carousel_slide ORDER BY display_order ASC, id ASC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "subtitle", column = "subtitle"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "imageFileName", column = "image_file_name"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    List<CarouselSlide> findAll();

    @Select("SELECT * FROM carousel_slide WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "title", column = "title"),
            @Result(property = "subtitle", column = "subtitle"),
            @Result(property = "imageUrl", column = "image_url"),
            @Result(property = "imageFileName", column = "image_file_name"),
            @Result(property = "displayOrder", column = "display_order"),
            @Result(property = "status", column = "status"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    CarouselSlide findById(@Param("id") Long id);

    @Insert("INSERT INTO carousel_slide (title, subtitle, image_url, image_file_name, display_order, status) " +
            "VALUES (#{title}, #{subtitle}, #{imageUrl}, #{imageFileName}, #{displayOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CarouselSlide slide);

    @Update("UPDATE carousel_slide SET title = #{title}, subtitle = #{subtitle}, image_url = #{imageUrl}, " +
            "image_file_name = #{imageFileName}, display_order = #{displayOrder}, status = #{status} WHERE id = #{id}")
    int update(CarouselSlide slide);

    @Delete("DELETE FROM carousel_slide WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE carousel_slide SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}

