package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.entity.Course;

import java.util.List;

public interface CourseService extends IService<Course> {

    Page<Course> pageWithTeacher(Page<Course> page, String courseNo, String courseName, String term, Long teacherId);

    Course getWithTeacherById(Long id);

    List<Course> listByTeacherId(Long teacherId);

    List<Course> listByTerm(String term);
}
