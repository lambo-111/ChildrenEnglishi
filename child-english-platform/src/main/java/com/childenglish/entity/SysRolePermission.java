package com.childenglish.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysRolePermission {
    private Long id;
    private Long roleId;
    private String permissionCode;
    private String permissionName;
    private Date createTime;
}