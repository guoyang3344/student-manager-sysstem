package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Clazz;
import com.example.student.entity.Score;
import com.example.student.entity.Student;
import com.example.student.entity.User;
import com.example.student.mapper.ClazzMapper;
import com.example.student.mapper.ScoreMapper;
import com.example.student.mapper.StudentMapper;
import com.example.student.mapper.UserMapper;
import com.example.student.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ClazzMapper clazzMapper;

    @Autowired
    private ScoreMapper scoreMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Page<Student> pageWithClass(Page<Student> page, String studentNo, String name, Long classId, Integer status) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(studentNo)) {
            wrapper.like(Student::getStudentNo, studentNo);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(Student::getName, name);
        }
        if (classId != null) {
            wrapper.eq(Student::getClassId, classId);
        }
        if (status != null) {
            wrapper.eq(Student::getStatus, status);
        }
        wrapper.orderByDesc(Student::getCreateTime);

        Page<Student> resultPage = this.page(page, wrapper);
        List<Student> students = resultPage.getRecords();

        for (Student student : students) {
            if (student.getClassId() != null) {
                Clazz clazz = clazzMapper.selectById(student.getClassId());
                if (clazz != null) {
                    student.setClassName(clazz.getClassName());
                    student.setClassCode(clazz.getClassCode());
                    student.setGrade(clazz.getGrade());
                    student.setMajor(clazz.getMajor());
                }
            }
        }
        resultPage.setRecords(students);
        return resultPage;
    }

    @Override
    public Student getWithClassById(Long id) {
        return baseMapper.selectStudentWithClassById(id);
    }

    @Override
    public Student getByStudentNo(String studentNo) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, studentNo);
        return this.getOne(wrapper);
    }

    @Override
    public Student getByUserId(Long userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        return this.getOne(wrapper);
    }

    @Override
    public String generateStudentNo(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            LocalDate now = LocalDate.now();
            prefix = "S" + now.format(DateTimeFormatter.ofPattern("yyyy"));
        }

        Long maxNo = baseMapper.getMaxStudentNoByPrefix(prefix);
        if (maxNo == null) {
            maxNo = 0L;
        }

        return prefix + String.format("%04d", maxNo + 1);
    }

    @Override
    @Transactional
    public Result<Student> addStudent(Student student) {
        String studentNo = student.getStudentNo();
        if (!StringUtils.hasText(studentNo)) {
            studentNo = generateStudentNo(null);
            student.setStudentNo(studentNo);
        }

        Student existStudent = getByStudentNo(studentNo);
        if (existStudent != null) {
            return Result.error("学号已存在");
        }

        User existUser = userMapper.selectUserWithRoleByUsername(studentNo);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(studentNo);
        String password = StringUtils.hasText(student.getPassword()) ? student.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(password));
        user.setName(student.getName());
        user.setRoleId(3L);
        user.setStatus(1);
        userMapper.insert(user);

        student.setUserId(user.getId());
        student.setStatus(1);
        this.save(student);

        return Result.success("添加成功", student);
    }

    @Override
    @Transactional
    public Result<Student> updateStudent(Student student) {
        Student existStudent = getById(student.getId());
        if (existStudent == null) {
            return Result.error("学生不存在");
        }

        if (StringUtils.hasText(student.getPassword())) {
            User user = userMapper.selectById(existStudent.getUserId());
            if (user != null) {
                user.setPassword(passwordEncoder.encode(student.getPassword()));
                user.setName(student.getName());
                userMapper.updateById(user);
            }
        } else {
            User user = userMapper.selectById(existStudent.getUserId());
            if (user != null) {
                user.setName(student.getName());
                userMapper.updateById(user);
            }
        }

        this.updateById(student);
        return Result.success("更新成功", getWithClassById(student.getId()));
    }

    @Override
    @Transactional
    public Result<String> deleteStudent(Long id) {
        Student student = getById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }

        if (student.getUserId() != null) {
            userMapper.deleteById(student.getUserId());
        }

        this.removeById(id);
        return Result.success("删除成功", null);
    }

    @Override
    public Result<List<Map<String, Object>>> getStudentScoresByStudentId(Long studentId) {
        List<Score> scores = scoreMapper.selectScoresByStudentId(studentId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Score score : scores) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", score.getId());
            map.put("courseName", score.getCourseName());
            map.put("courseNo", score.getCourseNo());
            map.put("term", score.getTerm());
            map.put("credit", score.getCredit());
            map.put("teacherName", score.getTeacherName());
            map.put("usualScore", score.getUsualScore());
            map.put("finalScore", score.getFinalScore());
            map.put("totalScore", score.getTotalScore());
            map.put("gpa", score.getGpa());
            map.put("status", score.getStatus());
            result.add(map);
        }

        return Result.success(result);
    }

    @Override
    public Result<BigDecimal> calculateGPA(Long studentId) {
        List<Score> scores = scoreMapper.selectScoresByStudentId(studentId);
        if (scores.isEmpty()) {
            return Result.success(BigDecimal.ZERO);
        }

        BigDecimal totalPoints = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (Score score : scores) {
            if (score.getStatus() != null && score.getStatus() == 1 && score.getGpa() != null && score.getCredit() != null) {
                totalPoints = totalPoints.add(score.getGpa().multiply(score.getCredit()));
                totalCredits = totalCredits.add(score.getCredit());
            }
        }

        if (totalCredits.compareTo(BigDecimal.ZERO) == 0) {
            return Result.success(BigDecimal.ZERO);
        }

        BigDecimal gpa = totalPoints.divide(totalCredits, 2, RoundingMode.HALF_UP);
        return Result.success(gpa);
    }

    @Override
    public Result<List<Map<String, Object>>> getRankByClass(Long classId, Long courseId) {
        List<Map<String, Object>> result = new ArrayList<>();

        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getClassId, classId);
        studentWrapper.eq(Student::getStatus, 1);
        List<Student> students = this.list(studentWrapper);

        for (Student student : students) {
            LambdaQueryWrapper<Score> scoreWrapper = new LambdaQueryWrapper<>();
            scoreWrapper.eq(Score::getStudentId, student.getId());
            scoreWrapper.eq(Score::getCourseId, courseId);
            scoreWrapper.eq(Score::getStatus, 1);
            Score score = scoreMapper.selectOne(scoreWrapper);

            Map<String, Object> map = new HashMap<>();
            map.put("studentId", student.getId());
            map.put("studentNo", student.getStudentNo());
            map.put("studentName", student.getName());
            map.put("totalScore", score != null ? score.getTotalScore() : null);
            map.put("gpa", score != null ? score.getGpa() : null);
            result.add(map);
        }

        result.sort((a, b) -> {
            BigDecimal scoreA = (BigDecimal) a.get("totalScore");
            BigDecimal scoreB = (BigDecimal) b.get("totalScore");
            if (scoreA == null && scoreB == null) return 0;
            if (scoreA == null) return 1;
            if (scoreB == null) return -1;
            return scoreB.compareTo(scoreA);
        });

        for (int i = 0; i < result.size(); i++) {
            result.get(i).put("rank", i + 1);
        }

        return Result.success(result);
    }
}
