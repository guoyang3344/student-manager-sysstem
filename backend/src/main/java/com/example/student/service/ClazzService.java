package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.entity.Clazz;

import java.util.List;

public interface ClazzService extends IService<Clazz> {

    Page<Clazz> pageWithStudentCount(Page<Clazz> page, String className, String grade, String major);

    List<Clazz> listAllAvailable();
}
