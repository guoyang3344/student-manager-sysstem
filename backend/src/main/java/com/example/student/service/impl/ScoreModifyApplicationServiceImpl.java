package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Score;
import com.example.student.entity.ScoreModifyApplication;
import com.example.student.mapper.ScoreMapper;
import com.example.student.mapper.ScoreModifyApplicationMapper;
import com.example.student.service.ScoreModifyApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ScoreModifyApplicationServiceImpl extends ServiceImpl<ScoreModifyApplicationMapper, ScoreModifyApplication> implements ScoreModifyApplicationService {

    @Autowired
    private ScoreMapper scoreMapper;

    @Override
    public Page<ScoreModifyApplication> pageWithDetail(Page<ScoreModifyApplication> page, Long studentId, Integer status) {
        LambdaQueryWrapper<ScoreModifyApplication> wrapper = new LambdaQueryWrapper<>();
        if (studentId != null) {
            wrapper.eq(ScoreModifyApplication::getStudentId, studentId);
        }
        if (status != null) {
            wrapper.eq(ScoreModifyApplication::getStatus, status);
        }
        wrapper.orderByDesc(ScoreModifyApplication::getCreateTime);

        Page<ScoreModifyApplication> resultPage = this.page(page, wrapper);
        List<ScoreModifyApplication> applications = resultPage.getRecords();

        for (ScoreModifyApplication app : applications) {
            ScoreModifyApplication detailApp = baseMapper.selectByIdWithDetail(app.getId());
            if (detailApp != null) {
                app.setStudentName(detailApp.getStudentName());
                app.setStudentNo(detailApp.getStudentNo());
                app.setCourseName(detailApp.getCourseName());
                app.setCourseNo(detailApp.getCourseNo());
                app.setTeacherName(detailApp.getTeacherName());
            }
        }
        resultPage.setRecords(applications);
        return resultPage;
    }

    @Override
    public ScoreModifyApplication getWithDetailById(Long id) {
        return baseMapper.selectByIdWithDetail(id);
    }

    @Override
    public List<ScoreModifyApplication> listByStudentId(Long studentId) {
        return baseMapper.selectByStudentId(studentId);
    }

    @Override
    @Transactional
    public Result<ScoreModifyApplication> applyModify(ScoreModifyApplication application) {
        Score score = scoreMapper.selectById(application.getScoreId());
        if (score == null) {
            return Result.error("成绩不存在");
        }

        LambdaQueryWrapper<ScoreModifyApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreModifyApplication::getScoreId, application.getScoreId());
        wrapper.eq(ScoreModifyApplication::getStatus, 0);
        ScoreModifyApplication existApp = this.getOne(wrapper);

        if (existApp != null) {
            return Result.error("该成绩已有待审批的修改申请");
        }

        application.setStudentId(score.getStudentId());
        application.setOriginalScore(score.getTotalScore());
        application.setStatus(0);
        this.save(application);

        return Result.success("申请提交成功", getWithDetailById(application.getId()));
    }

    @Override
    @Transactional
    public Result<ScoreModifyApplication> approve(Long id, String remark) {
        ScoreModifyApplication application = getById(id);
        if (application == null) {
            return Result.error("申请不存在");
        }

        if (application.getStatus() != 0) {
            return Result.error("该申请已处理");
        }

        application.setStatus(1);
        application.setAuditRemark(remark);
        this.updateById(application);

        Score score = scoreMapper.selectById(application.getScoreId());
        if (score != null) {
            score.setTotalScore(application.getApplyScore());
            score.setGpa(calculateGPAFromScore(application.getApplyScore()));
            scoreMapper.updateById(score);
        }

        return Result.success("审批通过", getWithDetailById(id));
    }

    @Override
    @Transactional
    public Result<ScoreModifyApplication> reject(Long id, String remark) {
        ScoreModifyApplication application = getById(id);
        if (application == null) {
            return Result.error("申请不存在");
        }

        if (application.getStatus() != 0) {
            return Result.error("该申请已处理");
        }

        application.setStatus(2);
        application.setAuditRemark(remark);
        this.updateById(application);

        return Result.success("审批驳回", getWithDetailById(id));
    }

    private BigDecimal calculateGPAFromScore(BigDecimal score) {
        if (score == null) {
            return new BigDecimal("0.0");
        }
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
