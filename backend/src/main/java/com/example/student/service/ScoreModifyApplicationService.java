package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.ScoreModifyApplication;

import java.util.List;

public interface ScoreModifyApplicationService extends IService<ScoreModifyApplication> {

    Page<ScoreModifyApplication> pageWithDetail(Page<ScoreModifyApplication> page, Long studentId, Integer status);

    ScoreModifyApplication getWithDetailById(Long id);

    List<ScoreModifyApplication> listByStudentId(Long studentId);

    Result<ScoreModifyApplication> applyModify(ScoreModifyApplication application);

    Result<ScoreModifyApplication> approve(Long id, String remark);

    Result<ScoreModifyApplication> reject(Long id, String remark);
}
