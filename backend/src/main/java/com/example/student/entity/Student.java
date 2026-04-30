package com.example.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;

    private String name;

    private Integer gender;

    private Long classId;

    private String phone;

    private String email;

    private String address;

    private Long userId;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private String classCode;

    @TableField(exist = false)
    private String grade;

    @TableField(exist = false)
    private String major;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String password;
}
