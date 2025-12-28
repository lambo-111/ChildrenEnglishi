package com.childenglish.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysRole {
    private Long roleId;
    private String roleName;
    private String roleKey;
    private String status;
    private Date createTime;
}