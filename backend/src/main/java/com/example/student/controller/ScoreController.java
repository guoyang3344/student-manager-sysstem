package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Score;
import com.example.student.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/score")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Score>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Integer status) {
        Page<Score> page = new Page<>(current, size);
        Page<Score> result = scoreService.pageWithDetail(page, studentId, courseId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Score> getById(@PathVariable Long id) {
        Score score = scoreService.getWithDetailById(id);
        return Result.success(score);
    }

    @GetMapping("/by-course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Score>> getByCourseId(@PathVariable Long courseId) {
        List<Score> scores = scoreService.listByCourseId(courseId);
        return Result.success(scores);
    }

    @GetMapping("/by-student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Score>> getByStudentId(@PathVariable Long studentId) {
        List<Score> scores = scoreService.listByStudentId(studentId);
        return Result.success(scores);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Score> add(@RequestBody Score score) {
        return scoreService.addScore(score);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Score> update(@RequestBody Score score) {
        return scoreService.updateScore(score);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> delete(@PathVariable Long id) {
        return scoreService.deleteScore(id);
    }

    @PostMapping("/input")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Score> inputScore(@RequestBody Score score) {
        return scoreService.inputScore(score);
    }

    @PostMapping("/batch-add")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Score>> batchAddScores(
            @RequestParam Long courseId,
            @RequestBody List<Long> studentIds) {
        return scoreService.batchAddScores(courseId, studentIds);
    }
}
