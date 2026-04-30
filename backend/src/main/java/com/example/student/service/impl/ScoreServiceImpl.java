package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Course;
import com.example.student.entity.Score;
import com.example.student.entity.Student;
import com.example.student.mapper.CourseMapper;
import com.example.student.mapper.ScoreMapper;
import com.example.student.mapper.StudentMapper;
import com.example.student.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Override
    public Page<Score> pageWithDetail(Page<Score> page, Long studentId, Long courseId, Integer status) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(Score::getStudentId, studentId);
        }
        if (courseId != null) {
            wrapper.eq(Score::getCourseId, courseId);
        }
        if (status != null) {
            wrapper.eq(Score::getStatus, status);
        }
        wrapper.orderByDesc(Score::getCreateTime);

        Page<Score> resultPage = this.page(page, wrapper);
        List<Score> scores = resultPage.getRecords();

        for (Score score : scores) {
            if (score.getStudentId() != null) {
                Student student = studentMapper.selectById(score.getStudentId());
                if (student != null) {
                    score.setStudentName(student.getName());
                    score.setStudentNo(student.getStudentNo());
                    score.setClassId(student.getClassId());
                }
            }
            if (score.getCourseId() != null) {
                Course course = courseMapper.selectById(score.getCourseId());
                if (course != null) {
                    score.setCourseName(course.getCourseName());
                    score.setCourseNo(course.getCourseNo());
                    score.setTerm(course.getTerm());
                    score.setCredit(course.getCredit());
                }
            }
        }
        resultPage.setRecords(scores);
        return resultPage;
    }

    @Override
    public Score getWithDetailById(Long id) {
        return baseMapper.selectScoreWithDetailById(id);
    }

    @Override
    public List<Score> listByCourseId(Long courseId) {
        return baseMapper.selectScoresByCourseId(courseId);
    }

    @Override
    public List<Score> listByStudentId(Long studentId) {
        return baseMapper.selectScoresByStudentId(studentId);
    }

    @Override
    public Result<Score> addScore(Score score) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStudentId, score.getStudentId());
        wrapper.eq(Score::getCourseId, score.getCourseId());
        Score existScore = this.getOne(wrapper);

        if (existScore != null) {
            return Result.error("该学生该课程成绩已存在");
        }

        this.save(score);
        return Result.success("添加成功", getWithDetailById(score.getId()));
    }

    @Override
    public Result<Score> updateScore(Score score) {
        this.updateById(score);
        return Result.success("更新成功", getWithDetailById(score.getId()));
    }

    @Override
    public Result<String> deleteScore(Long id) {
        this.removeById(id);
        return Result.success("删除成功", null);
    }

    @Override
    @Transactional
    public Result<List<Score>> batchAddScores(Long courseId, List<Long> studentIds) {
        for (Long studentId : studentIds) {
            LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Score::getStudentId, studentId);
            wrapper.eq(Score::getCourseId, courseId);
            Score existScore = this.getOne(wrapper);

            if (existScore == null) {
                Score score = new Score();
                score.setStudentId(studentId);
                score.setCourseId(courseId);
                score.setStatus(0);
                this.save(score);
            }
        }
        return Result.success("批量添加成功", listByCourseId(courseId));
    }

    @Override
    public Result<Score> inputScore(Score score) {
        Score existScore = getById(score.getId());
        if (existScore == null) {
            return Result.error("成绩记录不存在");
        }

        if (score.getUsualScore() != null && score.getFinalScore() != null) {
            BigDecimal total = score.getUsualScore().multiply(new BigDecimal("0.3"))
                    .add(score.getFinalScore().multiply(new BigDecimal("0.7")));
            score.setTotalScore(total.setScale(2, RoundingMode.HALF_UP));
        } else if (score.getTotalScore() == null && score.getUsualScore() != null) {
            score.setTotalScore(score.getUsualScore());
        } else if (score.getTotalScore() == null && score.getFinalScore() != null) {
            score.setTotalScore(score.getFinalScore());
        }

        if (score.getTotalScore() != null) {
            score.setGpa(calculateGPAFromScore(score.getTotalScore()));
            score.setStatus(1);
        }

        this.updateById(score);
        return Result.success("成绩录入成功", getWithDetailById(score.getId()));
    }

    private BigDecimal calculateGPAFromScore(BigDecimal score) {
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return new BigDecimal("4.0");
        } else if (score.compareTo(new BigDecimal("85")) >= 0) {
            return new BigDecimal("3.7");
        } else if (score.compareTo(new BigDecimal("82")) >= 0) {
            return new BigDecimal("3.3");
        } else if (score.compareTo(new BigDecimal("78")) >= 0) {
            return new BigDecimal("3.0");
        } else if (score.compareTo(new BigDecimal("75")) >= 0) {
            return new BigDecimal("2.7");
        } else if (score.compareTo(new BigDecimal("72")) >= 0) {
            return new BigDecimal("2.3");
        } else if (score.compareTo(new BigDecimal("68")) >= 0) {
            return new BigDecimal("2.0");
        } else if (score.compareTo(new BigDecimal("64")) >= 0) {
            return new BigDecimal("1.5");
        } else if (score.compareTo(new BigDecimal("60")) >= 0) {
            return new BigDecimal("1.0");
        } else {
            return new BigDecimal("0.0");
        }
    }
}
