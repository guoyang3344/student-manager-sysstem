package com.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩修改申请实体类
 */
@Data
@TableName("score_modification_apply")
public class ScoreModificationApply {

    @TableId(type = IdType.AUTO)
    private Long applyId;

    private Long scoreId;

    private Long studentId;

    private Long courseId;

    private Double originalScore;

    private Double requestedScore;

    private String reason;

    private Integer status;

    private String applicantName;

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
    private String courseNo;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String currentScore;
}
