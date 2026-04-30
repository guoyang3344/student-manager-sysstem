package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.Student;

import java.util.List;

/**
 * 学生服务接口
 */
public interface StudentService extends IService<Student> {

    /**
     * 分页查询学生列表
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param studentName 学生姓名（可选）
     * @param studentNo  学号（可选）
     * @param classId    班级ID（可选）
     * @return 分页结果
     */
    Page<Student> listStudents(Integer pageNum, Integer pageSize, String studentName, String studentNo, Long classId);

    /**
     * 根据ID获取学生信息（包含班级信息）
     *
     * @param studentId 学生ID
     * @return 学生信息
     */
    Student getStudentById(Long studentId);

    /**
     * 根据学号获取学生信息
     *
     * @param studentNo 学号
     * @return 学生信息
     */
    Student getStudentByNo(String studentNo);

    /**
     * 新增学生（自动生成学号）
     *
     * @param student 学生信息
     * @return 是否成功
     */
    boolean addStudent(Student student);

    /**
     * 更新学生信息
     *
     * @param student 学生信息
     * @return 是否成功
     */
    boolean updateStudent(Student student);

    /**
     * 删除学生
     *
     * @param studentId 学生ID
     * @return 是否成功
     */
    boolean deleteStudent(Long studentId);

    /**
     * 批量删除学生
     *
     * @param studentIds 学生ID列表
     * @return 是否成功
     */
    boolean deleteStudents(List<Long> studentIds);

    /**
     * 根据班级ID获取学生列表
     *
     * @param classId 班级ID
     * @return 学生列表
     */
    List<Student> listStudentsByClassId(Long classId);

    /**
     * 生成学号
     *
     * @param classId 班级ID
     * @return 生成的学号
     */
    String generateStudentNo(Long classId);
}
