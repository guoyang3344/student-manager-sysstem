package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.Student;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface StudentService extends IService<Student> {

    Page<Student> pageWithClass(Page<Student> page, String studentNo, String name, Long classId, Integer status);

    Student getWithClassById(Long id);

    Student getByStudentNo(String studentNo);

    Student getByUserId(Long userId);

    String generateStudentNo(String prefix);

    Result<Student> addStudent(Student student);

    Result<Student> updateStudent(Student student);

    Result<String> deleteStudent(Long id);

    Result<List<Map<String, Object>>> getStudentScoresByStudentId(Long studentId);

    Result<BigDecimal> calculateGPA(Long studentId);

    Result<List<Map<String, Object>>> getRankByClass(Long classId, Long courseId);
}
