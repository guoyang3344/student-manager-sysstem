package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.Course;
import com.example.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/course")
@CrossOrigin(origins = "*")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /**
     * 分页查询课程列表
     */
    @GetMapping("/list")
    public Result<Page<Course>> listCourses(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) String courseNo,
            @RequestParam(required = false) String semester) {
        Page<Course> page = courseService.listCourses(pageNum, pageSize, courseName, courseNo, semester);
        return Result.success(page);
    }

    /**
     * 获取所有课程列表
     */
    @GetMapping("/all")
    public Result<List<Course>> listAllCourses() {
        List<Course> courses = courseService.listAllCourses();
        return Result.success(courses);
    }

    /**
     * 根据ID获取课程信息
     */
    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(course);
    }

    /**
     * 根据课程编号获取课程信息
     */
    @GetMapping("/getByNo/{courseNo}")
    public Result<Course> getCourseByNo(@PathVariable String courseNo) {
        Course course = courseService.getCourseByNo(courseNo);
        if (course == null) {
            return Result.error("课程不存在");
        }
        return Result.success(course);
    }

    /**
     * 新增课程
     */
    @PostMapping("/add")
    public Result<Boolean> addCourse(@RequestBody Course course) {
        boolean result = courseService.addCourse(course);
        if (result) {
            return Result.success("新增成功", true);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新课程
     */
    @PutMapping("/update")
    public Result<Boolean> updateCourse(@RequestBody Course course) {
        boolean result = courseService.updateCourse(course);
        if (result) {
            return Result.success("更新成功", true);
        }
        return Result.error("更新失败");
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteCourse(@PathVariable Long id) {
        boolean result = courseService.deleteCourse(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除课程
     */
    @DeleteMapping("/deleteBatch")
    public Result<Boolean> deleteCourses(@RequestBody List<Long> ids) {
        boolean result = courseService.deleteCourses(ids);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 根据学期获取课程列表
     */
    @GetMapping("/getBySemester/{semester}")
    public Result<List<Course>> listCoursesBySemester(@PathVariable String semester) {
        List<Course> courses = courseService.listCoursesBySemester(semester);
        return Result.success(courses);
    }

    /**
     * 获取所有学期列表
     */
    @GetMapping("/semesters")
    public Result<List<String>> listAllSemesters() {
        List<String> semesters = courseService.listAllSemesters();
        return Result.success(semesters);
    }
}
