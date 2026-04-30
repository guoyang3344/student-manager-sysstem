package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.Teacher;

public interface TeacherService extends IService<Teacher> {

    Page<Teacher> pageWithCondition(Page<Teacher> page, String teacherNo, String name, String title);

    Teacher getByUserId(Long userId);

    Result<Teacher> addTeacher(Teacher teacher);

    Result<Teacher> updateTeacher(Teacher teacher);

    Result<String> deleteTeacher(Long id);
}
