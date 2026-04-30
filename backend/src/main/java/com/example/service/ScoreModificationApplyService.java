package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.ScoreModificationApply;

import java.util.List;

/**
 * 成绩修改申请服务接口
 */
public interface ScoreModificationApplyService extends IService<ScoreModificationApply> {

    /**
     * 分页查询成绩修改申请列表
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param studentName 学生姓名（可选）
     * @param studentNo  学号（可选）
     * @param courseName 课程名称（可选）
     * @param status     状态（可选）
     * @return 分页结果
     */
    Page<ScoreModificationApply> listApplies(Integer pageNum, Integer pageSize, String studentName,
                                               String studentNo, String courseName, Integer status);

    /**
     * 根据ID获取申请信息
     *
     * @param applyId 申请ID
     * @return 申请信息
     */
    ScoreModificationApply getApplyById(Long applyId);

    /**
     * 提交成绩修改申请
     *
     * @param apply 申请信息
     * @return 是否成功
     */
    boolean submitApply(ScoreModificationApply apply);

    /**
     * 审批申请
     *
     * @param applyId 申请ID
     * @param status  审批状态（1:通过, 2:拒绝）
     * @param comment 审批意见（可选）
     * @return 是否成功
     */
    boolean approveApply(Long applyId, Integer status, String comment);

    /**
     * 删除申请
     *
     * @param applyId 申请ID
     * @return 是否成功
     */
    boolean deleteApply(Long applyId);

    /**
     * 批量删除申请
     *
     * @param applyIds 申请ID列表
     * @return 是否成功
     */
    boolean deleteApplies(List<Long> applyIds);

    /**
     * 根据学生ID获取申请列表
     *
     * @param studentId 学生ID
     * @return 申请列表
     */
    List<ScoreModificationApply> listAppliesByStudentId(Long studentId);

    /**
     * 根据成绩ID获取申请列表
     *
     * @param scoreId 成绩ID
     * @return 申请列表
     */
    List<ScoreModificationApply> listAppliesByScoreId(Long scoreId);

    /**
     * 获取待审批的申请数量
     *
     * @return 待审批数量
     */
    long countPendingApplies();
}
