package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.Course;
import com.example.mapper.CourseMapper;
import com.example.service.CourseService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public Page<Course> listCourses(Integer pageNum, Integer pageSize, String courseName, String courseNo, String semester) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(courseName)) {
            queryWrapper.like(Course::getCourseName, courseName);
        }
        if (StringUtils.isNotBlank(courseNo)) {
            queryWrapper.like(Course::getCourseNo, courseNo);
        }
        if (StringUtils.isNotBlank(semester)) {
            queryWrapper.eq(Course::getSemester, semester);
        }

        queryWrapper.orderByDesc(Course::getCreateTime);
        return this.page(page, queryWrapper);
    }

    @Override
    public List<Course> listAllCourses() {
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Course::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public Course getCourseById(Long courseId) {
        return this.getById(courseId);
    }

    @Override
    public Course getCourseByNo(String courseNo) {
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Course::getCourseNo, courseNo);
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean addCourse(Course course) {
        return this.save(course);
    }

    @Override
    public boolean updateCourse(Course course) {
        return this.updateById(course);
    }

    @Override
    public boolean deleteCourse(Long courseId) {
        return this.removeById(courseId);
    }

    @Override
    public boolean deleteCourses(List<Long> courseIds) {
        return this.removeByIds(courseIds);
    }

    @Override
    public List<Course> listCoursesBySemester(String semester) {
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Course::getSemester, semester);
        queryWrapper.orderByDesc(Course::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<String> listAllSemesters() {
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Course::getSemester);
        queryWrapper.groupBy(Course::getSemester);
        queryWrapper.orderByDesc(Course::getSemester);
        List<Course> courses = this.list(queryWrapper);
        return courses.stream().map(Course::getSemester).distinct().collect(Collectors.toList());
    }
}
