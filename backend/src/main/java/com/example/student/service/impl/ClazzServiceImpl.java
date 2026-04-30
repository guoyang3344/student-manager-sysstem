package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.entity.Clazz;
import com.example.student.entity.Student;
import com.example.student.mapper.ClazzMapper;
import com.example.student.mapper.StudentMapper;
import com.example.student.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ClazzServiceImpl extends ServiceImpl<ClazzMapper, Clazz> implements ClazzService {

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public Page<Clazz> pageWithStudentCount(Page<Clazz> page, String className, String grade, String major) {
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(className)) {
            wrapper.like(Clazz::getClassName, className);
        }
        if (StringUtils.hasText(grade)) {
            wrapper.eq(Clazz::getGrade, grade);
        }
        if (StringUtils.hasText(major)) {
            wrapper.like(Clazz::getMajor, major);
        }
        wrapper.eq(Clazz::getStatus, 1);
        wrapper.orderByDesc(Clazz::getCreateTime);

        Page<Clazz> resultPage = this.page(page, wrapper);
        List<Clazz> classes = resultPage.getRecords();

        for (Clazz clazz : classes) {
            LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
            studentWrapper.eq(Student::getClassId, clazz.getId());
            studentWrapper.eq(Student::getStatus, 1);
            int count = studentMapper.selectCount(studentWrapper).intValue();
            clazz.setStudentCount(count);
        }
        resultPage.setRecords(classes);
        return resultPage;
    }

    @Override
    public List<Clazz> listAllAvailable() {
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Clazz::getStatus, 1);
        wrapper.orderByAsc(Clazz::getGrade);
        wrapper.orderByAsc(Clazz::getClassName);
        return this.list(wrapper);
    }
}
