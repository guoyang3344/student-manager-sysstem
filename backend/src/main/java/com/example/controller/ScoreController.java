package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.Score;
import com.example.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩管理控制器
 */
@RestController
@RequestMapping("/api/score")
@CrossOrigin(origins = "*")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    /**
     * 分页查询成绩列表
     */
    @GetMapping("/list")
    public Result<Page<Score>> listScores(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Integer status) {
        Page<Score> page = scoreService.listScores(pageNum, pageSize, studentName, studentNo, courseName, classId, status);
        return Result.success(page);
    }

    /**
     * 根据ID获取成绩信息
     */
    @GetMapping("/{id}")
    public Result<Score> getScoreById(@PathVariable Long id) {
        Score score = scoreService.getScoreById(id);
        if (score == null) {
            return Result.error("成绩记录不存在");
        }
        return Result.success(score);
    }

    /**
     * 新增成绩
     */
    @PostMapping("/add")
    public Result<Boolean> addScore(@RequestBody Score score) {
        boolean result = scoreService.addScore(score);
        if (result) {
            return Result.success("录入成功", true);
        }
        return Result.error("录入失败");
    }

    /**
     * 更新成绩
     */
    @PutMapping("/update")
    public Result<Boolean> updateScore(@RequestBody Score score) {
        boolean result = scoreService.updateScore(score);
        if (result) {
            return Result.success("更新成功", true);
        }
        return Result.error("更新失败");
    }

    /**
     * 删除成绩
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteScore(@PathVariable Long id) {
        boolean result = scoreService.deleteScore(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除成绩
     */
    @DeleteMapping("/deleteBatch")
    public Result<Boolean> deleteScores(@RequestBody List<Long> ids) {
        boolean result = scoreService.deleteScores(ids);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 根据学生ID获取成绩列表
     */
    @GetMapping("/getByStudent/{studentId}")
    public Result<List<Score>> listScoresByStudentId(@PathVariable Long studentId) {
        List<Score> scores = scoreService.listScoresByStudentId(studentId);
        return Result.success(scores);
    }

    /**
     * 根据学号获取成绩列表
     */
    @GetMapping("/getByStudentNo/{studentNo}")
    public Result<List<Score>> listScoresByStudentNo(@PathVariable String studentNo) {
        List<Score> scores = scoreService.listScoresByStudentNo(studentNo);
        return Result.success(scores);
    }

    /**
     * 根据课程ID获取成绩列表
     */
    @GetMapping("/getByCourse/{courseId}")
    public Result<List<Score>> listScoresByCourseId(@PathVariable Long courseId) {
        List<Score> scores = scoreService.listScoresByCourseId(courseId);
        return Result.success(scores);
    }

    /**
     * 批量录入成绩
     */
    @PostMapping("/batchAdd")
    public Result<Boolean> batchAddScores(@RequestBody List<Score> scores) {
        boolean result = scoreService.batchAddScores(scores);
        if (result) {
            return Result.success("批量录入成功", true);
        }
        return Result.error("批量录入失败");
    }

    /**
     * 计算GPA
     */
    @GetMapping("/calculateGPA/{studentId}")
    public Result<Double> calculateGPA(@PathVariable Long studentId) {
        Double gpa = scoreService.calculateGPA(studentId);
        return Result.success(gpa);
    }

    /**
     * 计算学生在班级中的排名
     */
    @GetMapping("/calculateRank/{studentId}")
    public Result<Map<String, Object>> calculateRank(@PathVariable Long studentId) {
        Map<String, Object> rankInfo = scoreService.calculateRank(studentId);
        return Result.success(rankInfo);
    }

    /**
     * 获取学生成绩详情（包含GPA和排名）
     */
    @GetMapping("/getStudentDetail/{studentId}")
    public Result<Map<String, Object>> getStudentScoreDetail(@PathVariable Long studentId) {
        Map<String, Object> detail = scoreService.getStudentScoreDetail(studentId);
        return Result.success(detail);
    }

    /**
     * 为学生创建课程成绩记录（未录入状态）
     */
    @PostMapping("/createRecord")
    public Result<Boolean> createScoreRecord(
            @RequestParam Long studentId,
            @RequestParam Long courseId) {
        boolean result = scoreService.createScoreRecord(studentId, courseId);
        if (result) {
            return Result.success("创建成功", true);
        }
        return Result.error("创建失败");
    }
}
