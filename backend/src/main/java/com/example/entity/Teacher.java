package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师实体类
 */
@Data
@TableName("teacher")
public class Teacher {

    @TableId(type = IdType.AUTO)
    private Long teacherId;

    private String teacherNo;

    private String teacherName;

    private String gender;

    private String email;

    private String phone;

    private String password;

    private Integer role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
