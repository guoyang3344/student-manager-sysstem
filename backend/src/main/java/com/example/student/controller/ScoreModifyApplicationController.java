package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Score;
import com.example.student.entity.ScoreModifyApplication;
import com.example.student.entity.Student;
import com.example.student.service.ScoreModifyApplicationService;
import com.example.student.service.ScoreService;
import com.example.student.service.StudentService;
import com.example.student.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/score-apply")
public class ScoreModifyApplicationController {

    @Autowired
    private ScoreModifyApplicationService scoreApplyService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<ScoreModifyApplication>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Integer status) {
        Page<ScoreModifyApplication> page = new Page<>(current, size);
        Page<ScoreModifyApplication> result = scoreApplyService.pageWithDetail(page, studentId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<ScoreModifyApplication> getById(@PathVariable Long id) {
        ScoreModifyApplication application = scoreApplyService.getWithDetailById(id);
        return Result.success(application);
    }

    @GetMapping("/by-student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<ScoreModifyApplication>> getByStudentId(@PathVariable Long studentId) {
        List<ScoreModifyApplication> applications = scoreApplyService.listByStudentId(studentId);
        return Result.success(applications);
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<ScoreModifyApplication> apply(
            @RequestHeader("Authorization") String authorization,
            @RequestBody ScoreModifyApplication application) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }

        Score score = scoreService.getById(application.getScoreId());
        if (score == null) {
            return Result.error("成绩记录不存在");
        }

        return scoreApplyService.applyModify(application);
    }

    @PostMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<ScoreModifyApplication> approve(
            @PathVariable Long id,
            @RequestBody(required = false) String remark) {
        return scoreApplyService.approve(id, remark);
    }

    @PostMapping("/reject/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<ScoreModifyApplication> reject(
            @PathVariable Long id,
            @RequestBody(required = false) String remark) {
        return scoreApplyService.reject(id, remark);
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<ScoreModifyApplication>> getMyApplications(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        List<ScoreModifyApplication> applications = scoreApplyService.listByStudentId(student.getId());
        return Result.success(applications);
    }
}
