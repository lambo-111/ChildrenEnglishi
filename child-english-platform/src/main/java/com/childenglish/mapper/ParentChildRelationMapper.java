package com.childenglish.mapper;

import com.childenglish.entity.ParentChildRelation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ParentChildRelationMapper {

    @Select("SELECT COUNT(*) FROM parent_child_relation WHERE parent_id = #{parentId} AND child_id = #{childId}")
    boolean existsByParentIdAndChildId(Long parentId, Long childId);

    @Select("SELECT child_id FROM parent_child_relation WHERE parent_id = #{parentId}")
    List<Long> selectChildIdsByParentId(Long parentId);

    @Insert("INSERT INTO parent_child_relation(parent_id, child_id, create_time) " +
            "VALUES (#{parentId}, #{childId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ParentChildRelation relation);
}