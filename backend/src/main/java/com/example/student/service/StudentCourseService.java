package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.StudentCourse;

import java.util.List;

public interface StudentCourseService extends IService<StudentCourse> {

    Page<StudentCourse> pageWithDetail(Page<StudentCourse> page, Long studentId, Long courseId);

    List<StudentCourse> listByStudentId(Long studentId);

    List<StudentCourse> listByCourseId(Long courseId);

    Result<StudentCourse> selectCourse(Long studentId, Long courseId);

    Result<String> cancelCourse(Long studentId, Long courseId);

    Result<List<StudentCourse>> batchSelectCourses(Long studentId, List<Long> courseIds);
}
