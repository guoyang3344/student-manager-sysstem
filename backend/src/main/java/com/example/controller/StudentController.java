package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.Student;
import com.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生管理控制器
 */
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 分页查询学生列表
     */
    @GetMapping("/list")
    public Result<Page<Student>> listStudents(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) Long classId) {
        Page<Student> page = studentService.listStudents(pageNum, pageSize, studentName, studentNo, classId);
        return Result.success(page);
    }

    /**
     * 根据ID获取学生信息
     */
    @GetMapping("/{id}")
    public Result<Student> getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }
        return Result.success(student);
    }

    /**
     * 根据学号获取学生信息
     */
    @GetMapping("/getByNo/{studentNo}")
    public Result<Student> getStudentByNo(@PathVariable String studentNo) {
        Student student = studentService.getStudentByNo(studentNo);
        if (student == null) {
            return Result.error("学生不存在");
        }
        return Result.success(student);
    }

    /**
     * 新增学生（自动生成学号）
     */
    @PostMapping("/add")
    public Result<Boolean> addStudent(@RequestBody Student student) {
        boolean result = studentService.addStudent(student);
        if (result) {
            return Result.success("新增成功", true);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新学生信息
     */
    @PutMapping("/update")
    public Result<Boolean> updateStudent(@RequestBody Student student) {
        boolean result = studentService.updateStudent(student);
        if (result) {
            return Result.success("更新成功", true);
        }
        return Result.error("更新失败");
    }

    /**
     * 删除学生
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteStudent(@PathVariable Long id) {
        boolean result = studentService.deleteStudent(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除学生
     */
    @DeleteMapping("/deleteBatch")
    public Result<Boolean> deleteStudents(@RequestBody List<Long> ids) {
        boolean result = studentService.deleteStudents(ids);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 根据班级ID获取学生列表
     */
    @GetMapping("/getByClass/{classId}")
    public Result<List<Student>> listStudentsByClassId(@PathVariable Long classId) {
        List<Student> students = studentService.listStudentsByClassId(classId);
        return Result.success(students);
    }

    /**
     * 生成学号
     */
    @GetMapping("/generateNo")
    public Result<String> generateStudentNo(
            @RequestParam(required = false) Long classId) {
        String studentNo = studentService.generateStudentNo(classId);
        return Result.success(studentNo);
    }
}
