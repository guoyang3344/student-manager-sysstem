package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.Score;

import java.util.List;
import java.util.Map;

/**
 * 成绩服务接口
 */
public interface ScoreService extends IService<Score> {

    /**
     * 分页查询成绩列表
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param studentName 学生姓名（可选）
     * @param studentNo  学号（可选）
     * @param courseName 课程名称（可选）
     * @param classId    班级ID（可选）
     * @param status     状态（可选）
     * @return 分页结果
     */
    Page<Score> listScores(Integer pageNum, Integer pageSize, String studentName, String studentNo,
                           String courseName, Long classId, Integer status);

    /**
     * 根据ID获取成绩信息
     *
     * @param scoreId 成绩ID
     * @return 成绩信息
     */
    Score getScoreById(Long scoreId);

    /**
     * 新增成绩
     *
     * @param score 成绩信息
     * @return 是否成功
     */
    boolean addScore(Score score);

    /**
     * 更新成绩
     *
     * @param score 成绩信息
     * @return 是否成功
     */
    boolean updateScore(Score score);

    /**
     * 删除成绩
     *
     * @param scoreId 成绩ID
     * @return 是否成功
     */
    boolean deleteScore(Long scoreId);

    /**
     * 批量删除成绩
     *
     * @param scoreIds 成绩ID列表
     * @return 是否成功
     */
    boolean deleteScores(List<Long> scoreIds);

    /**
     * 根据学生ID获取成绩列表
     *
     * @param studentId 学生ID
     * @return 成绩列表
     */
    List<Score> listScoresByStudentId(Long studentId);

    /**
     * 根据课程ID获取成绩列表
     *
     * @param courseId 课程ID
     * @return 成绩列表
     */
    List<Score> listScoresByCourseId(Long courseId);

    /**
     * 批量录入成绩
     *
     * @param scores 成绩列表
     * @return 是否成功
     */
    boolean batchAddScores(List<Score> scores);

    /**
     * 计算GPA
     *
     * @param studentId 学生ID
     * @return GPA值
     */
    Double calculateGPA(Long studentId);

    /**
     * 计算学生在班级中的排名
     *
     * @param studentId 学生ID
     * @return 排名信息（班级排名，总人数）
     */
    Map<String, Object> calculateRank(Long studentId);

    /**
     * 获取学生成绩详情（包含GPA和排名）
     *
     * @param studentId 学生ID
     * @return 成绩详情
     */
    Map<String, Object> getStudentScoreDetail(Long studentId);

    /**
     * 根据学生学号获取成绩列表
     *
     * @param studentNo 学号
     * @return 成绩列表
     */
    List<Score> listScoresByStudentNo(String studentNo);

    /**
     * 为学生创建课程成绩记录（未录入状态）
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 是否成功
     */
    boolean createScoreRecord(Long studentId, Long courseId);
}
