package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Student;
import com.example.student.entity.StudentCourse;
import com.example.student.service.StudentCourseService;
import com.example.student.service.StudentService;
import com.example.student.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student-course")
public class StudentCourseController {

    @Autowired
    private StudentCourseService studentCourseService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<StudentCourse>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId) {
        Page<StudentCourse> page = new Page<>(current, size);
        Page<StudentCourse> result = studentCourseService.pageWithDetail(page, studentId, courseId);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<StudentCourse> getById(@PathVariable Long id) {
        StudentCourse studentCourse = studentCourseService.getById(id);
        return Result.success(studentCourse);
    }

    @GetMapping("/by-student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<StudentCourse>> getByStudentId(@PathVariable Long studentId) {
        List<StudentCourse> studentCourses = studentCourseService.listByStudentId(studentId);
        return Result.success(studentCourses);
    }

    @GetMapping("/by-course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<StudentCourse>> getByCourseId(@PathVariable Long courseId) {
        List<StudentCourse> studentCourses = studentCourseService.listByCourseId(courseId);
        return Result.success(studentCourses);
    }

    @PostMapping("/select")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<StudentCourse> selectCourse(
            @RequestHeader("Authorization") String authorization,
            @RequestParam Long courseId) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return studentCourseService.selectCourse(student.getId(), courseId);
    }

    @PostMapping("/cancel")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<String> cancelCourse(
            @RequestHeader("Authorization") String authorization,
            @RequestParam Long courseId) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return studentCourseService.cancelCourse(student.getId(), courseId);
    }

    @GetMapping("/current/selected")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<StudentCourse>> getCurrentStudentSelectedCourses(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        List<StudentCourse> studentCourses = studentCourseService.listByStudentId(student.getId());
        return Result.success(studentCourses);
    }

    @PostMapping("/batch-select")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<StudentCourse>> batchSelectCourses(
            @RequestHeader("Authorization") String authorization,
            @RequestBody List<Long> courseIds) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return studentCourseService.batchSelectCourses(student.getId(), courseIds);
    }
}
