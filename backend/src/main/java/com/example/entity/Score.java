package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩实体类
 */
@Data
@TableName("score")
public class Score {

    @TableId(type = IdType.AUTO)
    private Long scoreId;

    private Long studentId;

    private Long courseId;

    private Double score;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Student student;

    @TableField(exist = false)
    private Course course;

    @TableField(exist = false)
    private String studentNo;

    @TableField(exist = false)
    private String studentName;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private String courseNo;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private Double credit;

    @TableField(exist = false)
    private String semester;

    @TableField(exist = false)
    private String gpa;

    @TableField(exist = false)
    private Integer rank;
}
