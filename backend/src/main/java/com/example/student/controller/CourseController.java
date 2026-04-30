package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Course;
import com.example.student.service.CourseService;
import com.example.student.service.StudentCourseService;
import com.example.student.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentCourseService studentCourseService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Course>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String courseNo,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) Long teacherId) {
        Page<Course> page = new Page<>(current, size);
        Page<Course> result = courseService.pageWithTeacher(page, courseNo, courseName, term, teacherId);
        return Result.success(result);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<List<Course>> list() {
        List<Course> courses = courseService.list();
        return Result.success(courses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getWithTeacherById(id);
        return Result.success(course);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Course> add(@RequestBody Course course) {
        course.setStatus(1);
        courseService.save(course);
        return Result.success("添加成功", course);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Course> update(@RequestBody Course course) {
        Course existCourse = courseService.getById(course.getId());
        if (existCourse == null) {
            return Result.error("课程不存在");
        }
        courseService.updateById(course);
        return Result.success("更新成功", course);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> delete(@PathVariable Long id) {
        Course course = courseService.getById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        courseService.removeById(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/teacher/current")
    @PreAuthorize("hasRole('TEACHER')")
    public Result<List<Course>> getCurrentTeacherCourses(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        List<Course> courses = courseService.listByTeacherId(userId);
        return Result.success(courses);
    }

    @GetMapping("/student/current")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<List<Course>> getCurrentStudentCourses(
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        return null;
    }

    @GetMapping("/by-term")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public Result<List<Course>> getCoursesByTerm(@RequestParam String term) {
        List<Course> courses = courseService.listByTerm(term);
        return Result.success(courses);
    }

    @PutMapping("/update-status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Course course = courseService.getById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }

        course.setStatus(status);
        courseService.updateById(course);

        return Result.success("状态更新成功", null);
    }
}
