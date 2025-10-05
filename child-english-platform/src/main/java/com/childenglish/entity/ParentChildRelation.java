package com.childenglish.entity;

import lombok.Data;
import java.util.Date;

@Data
public class ParentChildRelation {
    private Long id;
    private Long parentId;
    private Long childId;
    private Date createTime;
}