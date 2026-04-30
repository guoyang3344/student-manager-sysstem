package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.Score;

import java.util.List;

public interface ScoreService extends IService<Score> {

    Page<Score> pageWithDetail(Page<Score> page, Long studentId, Long courseId, Integer status);

    Score getWithDetailById(Long id);

    List<Score> listByCourseId(Long courseId);

    List<Score> listByStudentId(Long studentId);

    Result<Score> addScore(Score score);

    Result<Score> updateScore(Score score);

    Result<String> deleteScore(Long id);

    Result<List<Score>> batchAddScores(Long courseId, List<Long> studentIds);

    Result<Score> inputScore(Score score);
}
