package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.ClassInfo;
import com.example.entity.Course;
import com.example.entity.Score;
import com.example.entity.Student;
import com.example.mapper.ClassInfoMapper;
import com.example.mapper.CourseMapper;
import com.example.mapper.ScoreMapper;
import com.example.mapper.StudentMapper;
import com.example.service.ScoreService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 成绩服务实现类
 */
@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ClassInfoMapper classInfoMapper;

    @Override
    public Page<Score> listScores(Integer pageNum, Integer pageSize, String studentName, String studentNo,
                                   String courseName, Long classId, Integer status) {
        Page<Score> page = new Page<>(pageNum, pageSize);

        // 先查询学生ID
        List<Long> studentIds = null;
        if (StringUtils.isNotBlank(studentName) || StringUtils.isNotBlank(studentNo) || classId != null) {
            LambdaQueryWrapper<Student> studentQuery = new LambdaQueryWrapper<>();
            if (StringUtils.isNotBlank(studentName)) {
                studentQuery.like(Student::getStudentName, studentName);
            }
            if (StringUtils.isNotBlank(studentNo)) {
                studentQuery.like(Student::getStudentNo, studentNo);
            }
            if (classId != null) {
                studentQuery.eq(Student::getClassId, classId);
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

        // 查询成绩
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        if (studentIds != null && !studentIds.isEmpty()) {
            queryWrapper.in(Score::getStudentId, studentIds);
        }
        if (courseIds != null && !courseIds.isEmpty()) {
            queryWrapper.in(Score::getCourseId, courseIds);
        }
        if (status != null) {
            queryWrapper.eq(Score::getStatus, status);
        }

        queryWrapper.orderByDesc(Score::getCreateTime);
        Page<Score> scorePage = this.page(page, queryWrapper);

        // 填充学生和课程信息
        scorePage.getRecords().forEach(this::fillScoreInfo);

        return scorePage;
    }

    @Override
    public Score getScoreById(Long scoreId) {
        Score score = this.getById(scoreId);
        if (score != null) {
            fillScoreInfo(score);
        }
        return score;
    }

    @Override
    public boolean addScore(Score score) {
        // 检查是否已存在该学生该课程的成绩记录
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getStudentId, score.getStudentId());
        queryWrapper.eq(Score::getCourseId, score.getCourseId());
        Score existingScore = this.getOne(queryWrapper);

        if (existingScore != null) {
            // 更新已有记录
            existingScore.setScore(score.getScore());
            existingScore.setStatus(1); // 已录入
            return this.updateById(existingScore);
        } else {
            // 新增记录
            score.setStatus(1); // 已录入
            return this.save(score);
        }
    }

    @Override
    public boolean updateScore(Score score) {
        return this.updateById(score);
    }

    @Override
    public boolean deleteScore(Long scoreId) {
        return this.removeById(scoreId);
    }

    @Override
    public boolean deleteScores(List<Long> scoreIds) {
        return this.removeByIds(scoreIds);
    }

    @Override
    public List<Score> listScoresByStudentId(Long studentId) {
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getStudentId, studentId);
        queryWrapper.orderByDesc(Score::getCreateTime);
        List<Score> scores = this.list(queryWrapper);
        scores.forEach(this::fillScoreInfo);
        return scores;
    }

    @Override
    public List<Score> listScoresByCourseId(Long courseId) {
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getCourseId, courseId);
        queryWrapper.orderByDesc(Score::getCreateTime);
        List<Score> scores = this.list(queryWrapper);
        scores.forEach(this::fillScoreInfo);
        return scores;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddScores(List<Score> scores) {
        for (Score score : scores) {
            boolean result = addScore(score);
            if (!result) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Double calculateGPA(Long studentId) {
        List<Score> scores = listScoresByStudentId(studentId);

        if (scores.isEmpty()) {
            return 0.0;
        }

        // 筛选已录入的成绩
        List<Score> validScores = scores.stream()
                .filter(s -> s.getStatus() == 1 && s.getScore() != null)
                .collect(Collectors.toList());

        if (validScores.isEmpty()) {
            return 0.0;
        }

        double totalWeightedScore = 0.0;
        double totalCredit = 0.0;

        for (Score score : validScores) {
            Course course = courseMapper.selectById(score.getCourseId());
            if (course != null && course.getCredit() != null) {
                double gpaPoint = scoreToGPA(score.getScore());
                totalWeightedScore += gpaPoint * course.getCredit();
                totalCredit += course.getCredit();
            }
        }

        if (totalCredit == 0) {
            return 0.0;
        }

        return totalWeightedScore / totalCredit;
    }

    @Override
    public Map<String, Object> calculateRank(Long studentId) {
        Map<String, Object> result = new HashMap<>();

        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            result.put("rank", 0);
            result.put("total", 0);
            return result;
        }

        Long classId = student.getClassId();

        // 查询该班级所有学生
        LambdaQueryWrapper<Student> studentQuery = new LambdaQueryWrapper<>();
        studentQuery.eq(Student::getClassId, classId);
        List<Student> classStudents = studentMapper.selectList(studentQuery);

        if (classStudents.isEmpty()) {
            result.put("rank", 0);
            result.put("total", 0);
            return result;
        }

        // 计算每个学生的GPA和总分
        Map<Long, Double> studentGPA = new HashMap<>();
        for (Student s : classStudents) {
            Double gpa = calculateGPA(s.getStudentId());
            studentGPA.put(s.getStudentId(), gpa);
        }

        // 按GPA排序
        List<Map.Entry<Long, Double>> sortedStudents = studentGPA.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .collect(Collectors.toList());

        // 查找当前学生的排名
        int rank = 1;
        Double currentGPA = studentGPA.get(studentId);

        for (Map.Entry<Long, Double> entry : sortedStudents) {
            if (entry.getKey().equals(studentId)) {
                break;
            }
            if (!entry.getValue().equals(currentGPA)) {
                rank++;
            }
        }

        result.put("rank", rank);
        result.put("total", classStudents.size());
        result.put("gpa", String.format("%.2f", currentGPA));
        return result;
    }

    @Override
    public Map<String, Object> getStudentScoreDetail(Long studentId) {
        Map<String, Object> result = new HashMap<>();

        // 获取学生信息
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return result;
        }

        // 填充班级信息
        ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
        if (classInfo != null) {
            student.setClassInfo(classInfo);
            student.setClassName(classInfo.getClassName());
            student.setMajor(classInfo.getMajor());
            student.setGrade(classInfo.getGrade());
        }

        result.put("student", student);

        // 获取成绩列表
        List<Score> scores = listScoresByStudentId(studentId);

        // 计算GPA和排名
        Double gpa = calculateGPA(studentId);
        Map<String, Object> rankInfo = calculateRank(studentId);

        result.put("scores", scores);
        result.put("gpa", String.format("%.2f", gpa));
        result.put("rank", rankInfo.get("rank"));
        result.put("classTotal", rankInfo.get("total"));

        // 计算总分和平均分
        double totalScore = 0.0;
        int validCount = 0;
        for (Score score : scores) {
            if (score.getStatus() == 1 && score.getScore() != null) {
                totalScore += score.getScore();
                validCount++;
            }
        }
        double averageScore = validCount > 0 ? totalScore / validCount : 0.0;

        result.put("totalScore", String.format("%.2f", totalScore));
        result.put("averageScore", String.format("%.2f", averageScore));
        result.put("validCount", validCount);

        return result;
    }

    @Override
    public List<Score> listScoresByStudentNo(String studentNo) {
        Student student = null;
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getStudentNo, studentNo);
        student = studentMapper.selectOne(queryWrapper);

        if (student == null) {
            return new ArrayList<>();
        }

        return listScoresByStudentId(student.getStudentId());
    }

    @Override
    public boolean createScoreRecord(Long studentId, Long courseId) {
        // 检查是否已存在该学生该课程的成绩记录
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getStudentId, studentId);
        queryWrapper.eq(Score::getCourseId, courseId);
        Score existingScore = this.getOne(queryWrapper);

        if (existingScore != null) {
            return true; // 已存在，不重复创建
        }

        // 创建新的成绩记录（未录入状态）
        Score score = new Score();
        score.setStudentId(studentId);
        score.setCourseId(courseId);
        score.setStatus(0); // 未录入

        return this.save(score);
    }

    /**
     * 分数转GPA
     * 标准4.0 GPA计算方法
     * 90-100: 4.0
     * 85-89: 3.7
     * 82-84: 3.3
     * 78-81: 3.0
     * 75-77: 2.7
     * 72-74: 2.3
     * 68-71: 2.0
     * 64-67: 1.5
     * 60-63: 1.0
     * 0-59: 0.0
     */
    private double scoreToGPA(double score) {
        if (score >= 90) {
            return 4.0;
        } else if (score >= 85) {
            return 3.7;
        } else if (score >= 82) {
            return 3.3;
        } else if (score >= 78) {
            return 3.0;
        } else if (score >= 75) {
            return 2.7;
        } else if (score >= 72) {
            return 2.3;
        } else if (score >= 68) {
            return 2.0;
        } else if (score >= 64) {
            return 1.5;
        } else if (score >= 60) {
            return 1.0;
        } else {
            return 0.0;
        }
    }

    /**
     * 填充成绩关联信息
     */
    private void fillScoreInfo(Score score) {
        if (score.getStudentId() != null) {
            Student student = studentMapper.selectById(score.getStudentId());
            if (student != null) {
                score.setStudent(student);
                score.setStudentNo(student.getStudentNo());
                score.setStudentName(student.getStudentName());

                // 填充班级信息
                if (student.getClassId() != null) {
                    ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
                    if (classInfo != null) {
                        score.setClassName(classInfo.getClassName());
                    }
                }
            }
        }

        if (score.getCourseId() != null) {
            Course course = courseMapper.selectById(score.getCourseId());
            if (course != null) {
                score.setCourse(course);
                score.setCourseNo(course.getCourseNo());
                score.setCourseName(course.getCourseName());
                score.setCredit(course.getCredit());
                score.setSemester(course.getSemester());

                // 计算GPA
                if (score.getScore() != null && score.getStatus() == 1) {
                    double gpaPoint = scoreToGPA(score.getScore());
                    score.setGpa(String.format("%.1f", gpaPoint));
                }
            }
        }
    }
}
