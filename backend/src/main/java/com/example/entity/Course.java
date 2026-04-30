package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程实体类
 */
@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long courseId;

    private String courseNo;

    private String courseName;

    private Double credit;

    private Integer hours;

    private String semester;

    private String teacherName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
