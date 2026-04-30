package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.ScoreModificationApply;
import com.example.service.ScoreModificationApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 成绩修改申请控制器
 */
@RestController
@RequestMapping("/api/apply")
@CrossOrigin(origins = "*")
public class ScoreModificationApplyController {

    @Autowired
    private ScoreModificationApplyService applyService;

    /**
     * 分页查询成绩修改申请列表
     */
    @GetMapping("/list")
    public Result<Page<ScoreModificationApply>> listApplies(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Integer status) {
        Page<ScoreModificationApply> page = applyService.listApplies(pageNum, pageSize, studentName, studentNo, courseName, status);
        return Result.success(page);
    }

    /**
     * 根据ID获取申请信息
     */
    @GetMapping("/{id}")
    public Result<ScoreModificationApply> getApplyById(@PathVariable Long id) {
        ScoreModificationApply apply = applyService.getApplyById(id);
        if (apply == null) {
            return Result.error("申请记录不存在");
        }
        return Result.success(apply);
    }

    /**
     * 提交成绩修改申请
     */
    @PostMapping("/submit")
    public Result<Boolean> submitApply(@RequestBody ScoreModificationApply apply) {
        boolean result = applyService.submitApply(apply);
        if (result) {
            return Result.success("申请提交成功", true);
        }
        return Result.error("申请提交失败，请检查是否已有未处理的申请");
    }

    /**
     * 审批申请
     */
    @PostMapping("/approve")
    public Result<Boolean> approveApply(
            @RequestParam Long applyId,
            @RequestParam Integer status,
            @RequestParam(required = false) String comment) {
        boolean result = applyService.approveApply(applyId, status, comment);
        if (result) {
            String message = status == 1 ? "审批通过" : "审批拒绝";
            return Result.success(message, true);
        }
        return Result.error("审批失败");
    }

    /**
     * 删除申请
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteApply(@PathVariable Long id) {
        boolean result = applyService.deleteApply(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除申请
     */
    @DeleteMapping("/deleteBatch")
    public Result<Boolean> deleteApplies(@RequestBody List<Long> ids) {
        boolean result = applyService.deleteApplies(ids);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 根据学生ID获取申请列表
     */
    @GetMapping("/getByStudent/{studentId}")
    public Result<List<ScoreModificationApply>> listAppliesByStudentId(@PathVariable Long studentId) {
        List<ScoreModificationApply> applies = applyService.listAppliesByStudentId(studentId);
        return Result.success(applies);
    }

    /**
     * 根据成绩ID获取申请列表
     */
    @GetMapping("/getByScore/{scoreId}")
    public Result<List<ScoreModificationApply>> listAppliesByScoreId(@PathVariable Long scoreId) {
        List<ScoreModificationApply> applies = applyService.listAppliesByScoreId(scoreId);
        return Result.success(applies);
    }

    /**
     * 获取待审批的申请数量
     */
    @GetMapping("/pendingCount")
    public Result<Long> countPendingApplies() {
        Long count = applyService.countPendingApplies();
        return Result.success(count);
    }
}
