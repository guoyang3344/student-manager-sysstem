package com.example.student.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score_modify_application")
public class ScoreModifyApplication implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scoreId;

    private Long studentId;

    private Long teacherId;

    private BigDecimal originalScore;

    private BigDecimal applyScore;

    private String reason;

    private Integer status;

    private String auditRemark;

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
    private String teacherName;
}
