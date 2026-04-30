package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Teacher;
import com.example.student.entity.User;
import com.example.student.mapper.TeacherMapper;
import com.example.student.mapper.UserMapper;
import com.example.student.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Page<Teacher> pageWithCondition(Page<Teacher> page, String teacherNo, String name, String title) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(teacherNo)) {
            wrapper.like(Teacher::getTeacherNo, teacherNo);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(Teacher::getName, name);
        }
        if (StringUtils.hasText(title)) {
            wrapper.like(Teacher::getTitle, title);
        }
        wrapper.eq(Teacher::getStatus, 1);
        wrapper.orderByDesc(Teacher::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public Teacher getByUserId(Long userId) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        return this.getOne(wrapper);
    }

    @Override
    @Transactional
    public Result<Teacher> addTeacher(Teacher teacher) {
        String teacherNo = teacher.getTeacherNo();
        if (!StringUtils.hasText(teacherNo)) {
            LocalDate now = LocalDate.now();
            String prefix = "T" + now.format(DateTimeFormatter.ofPattern("yyyy"));
            LambdaQueryWrapper<Teacher> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.likeRight(Teacher::getTeacherNo, prefix);
            Long count = this.count(countWrapper);
            teacherNo = prefix + String.format("%04d", count + 1);
            teacher.setTeacherNo(teacherNo);
        }

        LambdaQueryWrapper<Teacher> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Teacher::getTeacherNo, teacherNo);
        Teacher existTeacher = this.getOne(existWrapper);
        if (existTeacher != null) {
            return Result.error("工号已存在");
        }

        User existUser = userMapper.selectUserWithRoleByUsername(teacherNo);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(teacherNo);
        String password = StringUtils.hasText(teacher.getPhone()) ? teacher.getPhone() : "123456";
        user.setPassword(passwordEncoder.encode(password));
        user.setName(teacher.getName());
        user.setRoleId(2L);
        user.setStatus(1);
        userMapper.insert(user);

        teacher.setUserId(user.getId());
        teacher.setStatus(1);
        this.save(teacher);

        return Result.success("添加成功", teacher);
    }

    @Override
    @Transactional
    public Result<Teacher> updateTeacher(Teacher teacher) {
        Teacher existTeacher = getById(teacher.getId());
        if (existTeacher == null) {
            return Result.error("教师不存在");
        }

        if (existTeacher.getUserId() != null) {
            User user = userMapper.selectById(existTeacher.getUserId());
            if (user != null) {
                user.setName(teacher.getName());
                userMapper.updateById(user);
            }
        }

        this.updateById(teacher);
        return Result.success("更新成功", getById(teacher.getId()));
    }

    @Override
    @Transactional
    public Result<String> deleteTeacher(Long id) {
        Teacher teacher = getById(id);
        if (teacher == null) {
            return Result.error("教师不存在");
        }

        if (teacher.getUserId() != null) {
            userMapper.deleteById(teacher.getUserId());
        }

        this.removeById(id);
        return Result.success("删除成功", null);
    }
}
