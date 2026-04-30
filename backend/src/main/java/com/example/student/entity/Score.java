package com.example.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long courseId;

    private BigDecimal usualScore;

    private BigDecimal finalScore;

    private BigDecimal totalScore;

    private BigDecimal gpa;

    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String studentName;

    @TableField(exist = false)
    private String studentNo;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String courseNo;

    @TableField(exist = false)
    private String term;

    @TableField(exist = false)
    private BigDecimal credit;

    @TableField(exist = false)
    private String teacherName;

    @TableField(exist = false)
    private Long classId;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private Integer rank;
}
