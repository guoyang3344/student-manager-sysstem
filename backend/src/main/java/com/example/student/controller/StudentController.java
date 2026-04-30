package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Student;
import com.example.student.service.StudentService;
import com.example.student.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Student>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Integer status) {
        Page<Student> page = new Page<>(current, size);
        Page<Student> result = studentService.pageWithClass(page, studentNo, name, classId, status);
        return Result.success(result);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Student>> list() {
        List<Student> students = studentService.list();
        return Result.success(students);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getWithClassById(id);
        return Result.success(student);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Student> add(@RequestBody Student student) {
        return studentService.addStudent(student);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Student> update(@RequestBody Student student) {
        return studentService.updateStudent(student);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> delete(@PathVariable Long id) {
        return studentService.deleteStudent(id);
    }

    @GetMapping("/generate-no")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<String> generateStudentNo(@RequestParam(required = false) String prefix) {
        String studentNo = studentService.generateStudentNo(prefix);
        return Result.success(studentNo);
    }

    @GetMapping("/current")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Student> getCurrentStudent(@RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student != null) {
            student = studentService.getWithClassById(student.getId());
        }
        return Result.success(student);
    }

    @GetMapping("/current/scores")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<Map<String, Object>>> getCurrentStudentScores(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return studentService.getStudentScoresByStudentId(student.getId());
    }

    @GetMapping("/current/gpa")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<BigDecimal> getCurrentStudentGPA(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        Student student = studentService.getByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return studentService.calculateGPA(student.getId());
    }

    @GetMapping("/rank/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Map<String, Object>>> getRankByClass(
            @PathVariable Long classId,
            @RequestParam(required = false) Long courseId) {
        return studentService.getRankByClass(classId, courseId);
    }

    @PutMapping("/update-status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Student student = studentService.getById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }

        student.setStatus(status);
        studentService.updateById(student);

        return Result.success("状态更新成功", null);
    }
}
