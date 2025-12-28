package com.childenglish.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysMenu {
    private Long menuId;
    private String menuName;
    private Long parentId;
    private Integer orderNum;
    private String path;
    private String component;
    private String menuType;
    private String visible;
    private String perms;
    private Date createTime;
}