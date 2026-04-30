package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Course;
import com.example.student.entity.Score;
import com.example.student.entity.Student;
import com.example.student.entity.StudentCourse;
import com.example.student.mapper.CourseMapper;
import com.example.student.mapper.ScoreMapper;
import com.example.student.mapper.StudentCourseMapper;
import com.example.student.mapper.StudentMapper;
import com.example.student.service.StudentCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentCourseServiceImpl extends ServiceImpl<StudentCourseMapper, StudentCourse> implements StudentCourseService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScoreMapper scoreMapper;

    @Override
    public Page<StudentCourse> pageWithDetail(Page<StudentCourse> page, Long studentId, Long courseId) {
        LambdaQueryWrapper<StudentCourse> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(StudentCourse::getStudentId, studentId);
        }
        if (courseId != null) {
            wrapper.eq(StudentCourse::getCourseId, courseId);
        }
        wrapper.eq(StudentCourse::getStatus, 1);
        wrapper.orderByDesc(StudentCourse::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public List<StudentCourse> listByStudentId(Long studentId) {
        return baseMapper.selectStudentCoursesByStudentId(studentId);
    }

    @Override
    public List<StudentCourse> listByCourseId(Long courseId) {
        return baseMapper.selectStudentCoursesByCourseId(courseId);
    }

    @Override
    @Transactional
    public Result<StudentCourse> selectCourse(Long studentId, Long courseId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return Result.error("学生不存在");
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return Result.error("课程不存在");
        }

        LambdaQueryWrapper<StudentCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentCourse::getStudentId, studentId);
        wrapper.eq(StudentCourse::getCourseId, courseId);
        StudentCourse existSC = this.getOne(wrapper);

        if (existSC != null) {
            if (existSC.getStatus() == 1) {
                return Result.error("已选择该课程");
            } else {
                existSC.setStatus(1);
                existSC.setSelectTime(LocalDateTime.now());
                this.updateById(existSC);
                return Result.success("选课成功", existSC);
            }
        }

        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudentId(studentId);
        studentCourse.setCourseId(courseId);
        studentCourse.setSelectTime(LocalDateTime.now());
        studentCourse.setStatus(1);
        this.save(studentCourse);

        LambdaQueryWrapper<Score> scoreWrapper = new LambdaQueryWrapper<>();
        scoreWrapper.eq(Score::getStudentId, studentId);
        scoreWrapper.eq(Score::getCourseId, courseId);
        Score existScore = scoreMapper.selectOne(scoreWrapper);

        if (existScore == null) {
            Score score = new Score();
            score.setStudentId(studentId);
            score.setCourseId(courseId);
            score.setStatus(0);
            scoreMapper.insert(score);
        }

        return Result.success("选课成功", studentCourse);
    }

    @Override
    @Transactional
    public Result<String> cancelCourse(Long studentId, Long courseId) {
        LambdaQueryWrapper<StudentCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentCourse::getStudentId, studentId);
        wrapper.eq(StudentCourse::getCourseId, courseId);
        StudentCourse existSC = this.getOne(wrapper);

        if (existSC == null || existSC.getStatus() == 0) {
            return Result.error("未选择该课程");
        }

        existSC.setStatus(0);
        this.updateById(existSC);

        return Result.success("取消选课成功", null);
    }

    @Override
    @Transactional
    public Result<List<StudentCourse>> batchSelectCourses(Long studentId, List<Long> courseIds) {
        for (Long courseId : courseIds) {
            selectCourse(studentId, courseId);
        }
        return Result.success("批量选课成功", listByStudentId(studentId));
    }
}
