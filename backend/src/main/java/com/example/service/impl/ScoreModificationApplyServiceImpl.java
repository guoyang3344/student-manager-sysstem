package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.Course;
import com.example.entity.Score;
import com.example.entity.ScoreModificationApply;
import com.example.entity.Student;
import com.example.mapper.CourseMapper;
import com.example.mapper.ScoreMapper;
import com.example.mapper.ScoreModificationApplyMapper;
import com.example.mapper.StudentMapper;
import com.example.service.ScoreModificationApplyService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 成绩修改申请服务实现类
 */
@Service
public class ScoreModificationApplyServiceImpl extends ServiceImpl<ScoreModificationApplyMapper, ScoreModificationApply> implements ScoreModificationApplyService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScoreMapper scoreMapper;

    @Override
    public Page<ScoreModificationApply> listApplies(Integer pageNum, Integer pageSize, String studentName,
                                                      String studentNo, String courseName, Integer status) {
        Page<ScoreModificationApply> page = new Page<>(pageNum, pageSize);

        // 先查询学生ID
        List<Long> studentIds = null;
        if (StringUtils.isNotBlank(studentName) || StringUtils.isNotBlank(studentNo)) {
            LambdaQueryWrapper<Student> studentQuery = new LambdaQueryWrapper<>();
            if (StringUtils.isNotBlank(studentName)) {
                studentQuery.like(Student::getStudentName, studentName);
            }
            if (StringUtils.isNotBlank(studentNo)) {
                studentQuery.like(Student::getStudentNo, studentNo);
            }
            List<Student> students = studentMapper.selectList(studentQuery);
            studentIds = students.stream().map(Student::getStudentId).collect(Collectors.toList());

            // 如果没有匹配的学生，直接返回空结果
            if (studentIds.isEmpty()) {
                return new Page<>(pageNum, pageSize);
            }
        }

        // 查询课程ID
        List<Long> courseIds = null;
        if (StringUtils.isNotBlank(courseName)) {
            LambdaQueryWrapper<Course> courseQuery = new LambdaQueryWrapper<>();
            courseQuery.like(Course::getCourseName, courseName);
            List<Course> courses = courseMapper.selectList(courseQuery);
            courseIds = courses.stream().map(Course::getCourseId).collect(Collectors.toList());

            // 如果没有匹配的课程，直接返回空结果
            if (courseIds.isEmpty()) {
                return new Page<>(pageNum, pageSize);
            }
        }

        // 查询申请
        LambdaQueryWrapper<ScoreModificationApply> queryWrapper = new LambdaQueryWrapper<>();
        if (studentIds != null && !studentIds.isEmpty()) {
            queryWrapper.in(ScoreModificationApply::getStudentId, studentIds);
        }
        if (courseIds != null && !courseIds.isEmpty()) {
            queryWrapper.in(ScoreModificationApply::getCourseId, courseIds);
        }
        if (status != null) {
            queryWrapper.eq(ScoreModificationApply::getStatus, status);
        }

        queryWrapper.orderByDesc(ScoreModificationApply::getCreateTime);
        Page<ScoreModificationApply> applyPage = this.page(page, queryWrapper);

        // 填充学生和课程信息
        applyPage.getRecords().forEach(this::fillApplyInfo);

        return applyPage;
    }

    @Override
    public ScoreModificationApply getApplyById(Long applyId) {
        ScoreModificationApply apply = this.getById(applyId);
        if (apply != null) {
            fillApplyInfo(apply);
        }
        return apply;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitApply(ScoreModificationApply apply) {
        // 检查该成绩是否已有未处理的申请
        LambdaQueryWrapper<ScoreModificationApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ScoreModificationApply::getScoreId, apply.getScoreId());
        queryWrapper.eq(ScoreModificationApply::getStatus, 0); // 待审批
        ScoreModificationApply existingApply = this.getOne(queryWrapper);

        if (existingApply != null) {
            // 已有未处理的申请，不允许重复提交
            return false;
        }

        // 获取原成绩
        Score score = scoreMapper.selectById(apply.getScoreId());
        if (score == null) {
            return false;
        }

        // 设置原成绩
        apply.setOriginalScore(score.getScore());
        apply.setStudentId(score.getStudentId());
        apply.setCourseId(score.getCourseId());
        apply.setStatus(0); // 待审批

        // 获取学生信息
        Student student = studentMapper.selectById(score.getStudentId());
        if (student != null) {
            apply.setApplicantName(student.getStudentName());
        }

        // 保存申请
        boolean result = this.save(apply);

        if (result) {
            // 更新成绩状态为修改申请中
            score.setStatus(2);
            scoreMapper.updateById(score);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveApply(Long applyId, Integer status, String comment) {
        ScoreModificationApply apply = this.getById(applyId);
        if (apply == null) {
            return false;
        }

        // 检查是否已经审批过
        if (apply.getStatus() != 0) {
            return false;
        }

        // 更新申请状态
        apply.setStatus(status);
        boolean result = this.updateById(apply);

        if (result && status == 1) {
            // 审批通过，更新成绩
            Score score = scoreMapper.selectById(apply.getScoreId());
            if (score != null) {
                score.setScore(apply.getRequestedScore());
                score.setStatus(1); // 已录入
                scoreMapper.updateById(score);
            }
        } else if (result && status == 2) {
            // 审批拒绝，恢复成绩状态
            Score score = scoreMapper.selectById(apply.getScoreId());
            if (score != null) {
                score.setStatus(1); // 已录入
                scoreMapper.updateById(score);
            }
        }

        return result;
    }

    @Override
    public boolean deleteApply(Long applyId) {
        return this.removeById(applyId);
    }

    @Override
    public boolean deleteApplies(List<Long> applyIds) {
        return this.removeByIds(applyIds);
    }

    @Override
    public List<ScoreModificationApply> listAppliesByStudentId(Long studentId) {
        LambdaQueryWrapper<ScoreModificationApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ScoreModificationApply::getStudentId, studentId);
        queryWrapper.orderByDesc(ScoreModificationApply::getCreateTime);
        List<ScoreModificationApply> applies = this.list(queryWrapper);
        applies.forEach(this::fillApplyInfo);
        return applies;
    }

    @Override
    public List<ScoreModificationApply> listAppliesByScoreId(Long scoreId) {
        LambdaQueryWrapper<ScoreModificationApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ScoreModificationApply::getScoreId, scoreId);
        queryWrapper.orderByDesc(ScoreModificationApply::getCreateTime);
        List<ScoreModificationApply> applies = this.list(queryWrapper);
        applies.forEach(this::fillApplyInfo);
        return applies;
    }

    @Override
    public long countPendingApplies() {
        LambdaQueryWrapper<ScoreModificationApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ScoreModificationApply::getStatus, 0); // 待审批
        return this.count(queryWrapper);
    }

    /**
     * 填充申请关联信息
     */
    private void fillApplyInfo(ScoreModificationApply apply) {
        if (apply.getStudentId() != null) {
            Student student = studentMapper.selectById(apply.getStudentId());
            if (student != null) {
                apply.setStudent(student);
                apply.setStudentNo(student.getStudentNo());
                apply.setStudentName(student.getStudentName());
            }
        }

        if (apply.getCourseId() != null) {
            Course course = courseMapper.selectById(apply.getCourseId());
            if (course != null) {
                apply.setCourse(course);
                apply.setCourseNo(course.getCourseNo());
                apply.setCourseName(course.getCourseName());
            }
        }

        // 设置当前成绩状态
        if (apply.getScoreId() != null) {
            Score score = scoreMapper.selectById(apply.getScoreId());
            if (score != null && score.getScore() != null) {
                apply.setCurrentScore(String.format("%.2f", score.getScore()));
            }
        }
    }
}
