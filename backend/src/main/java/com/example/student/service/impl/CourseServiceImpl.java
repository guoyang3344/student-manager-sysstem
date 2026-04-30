package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.entity.Course;
import com.example.student.entity.StudentCourse;
import com.example.student.entity.Teacher;
import com.example.student.mapper.CourseMapper;
import com.example.student.mapper.StudentCourseMapper;
import com.example.student.mapper.TeacherMapper;
import com.example.student.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Override
    public Page<Course> pageWithTeacher(Page<Course> page, String courseNo, String courseName, String term, Long teacherId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(courseNo)) {
            wrapper.like(Course::getCourseNo, courseNo);
        }
        if (StringUtils.hasText(courseName)) {
            wrapper.like(Course::getCourseName, courseName);
        }
        if (StringUtils.hasText(term)) {
            wrapper.eq(Course::getTerm, term);
        }
        if (teacherId != null) {
            wrapper.eq(Course::getTeacherId, teacherId);
        }
        wrapper.eq(Course::getStatus, 1);
        wrapper.orderByDesc(Course::getTerm);
        wrapper.orderByDesc(Course::getCreateTime);

        Page<Course> resultPage = this.page(page, wrapper);
        List<Course> courses = resultPage.getRecords();

        for (Course course : courses) {
            if (course.getTeacherId() != null) {
                Teacher teacher = teacherMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    course.setTeacherName(teacher.getName());
                }
            }
            LambdaQueryWrapper<StudentCourse> scWrapper = new LambdaQueryWrapper<>();
            scWrapper.eq(StudentCourse::getCourseId, course.getId());
            scWrapper.eq(StudentCourse::getStatus, 1);
            int count = studentCourseMapper.selectCount(scWrapper).intValue();
            course.setStudentCount(count);
        }
        resultPage.setRecords(courses);
        return resultPage;
    }

    @Override
    public Course getWithTeacherById(Long id) {
        Course course = baseMapper.selectCourseWithTeacherById(id);
        if (course != null) {
            LambdaQueryWrapper<StudentCourse> scWrapper = new LambdaQueryWrapper<>();
            scWrapper.eq(StudentCourse::getCourseId, course.getId());
            scWrapper.eq(StudentCourse::getStatus, 1);
            int count = studentCourseMapper.selectCount(scWrapper).intValue();
            course.setStudentCount(count);
        }
        return course;
    }

    @Override
    public List<Course> listByTeacherId(Long teacherId) {
        return baseMapper.selectCoursesByTeacherId(teacherId);
    }

    @Override
    public List<Course> listByTerm(String term) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getTerm, term);
        wrapper.eq(Course::getStatus, 1);
        return this.list(wrapper);
    }
}
