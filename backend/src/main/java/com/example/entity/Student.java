package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生实体类
 */
@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long studentId;

    private String studentNo;

    private String studentName;

    private String gender;

    private Long classId;

    private String email;

    private String phone;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private ClassInfo classInfo;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private String major;

    @TableField(exist = false)
    private String grade;
}
