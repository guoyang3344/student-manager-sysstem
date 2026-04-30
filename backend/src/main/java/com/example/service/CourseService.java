package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.Course;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService extends IService<Course> {

    /**
     * 分页查询课程列表
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param courseName 课程名称（可选）
     * @param courseNo   课程编号（可选）
     * @param semester   开课学期（可选）
     * @return 分页结果
     */
    Page<Course> listCourses(Integer pageNum, Integer pageSize, String courseName, String courseNo, String semester);

    /**
     * 获取所有课程列表
     *
     * @return 课程列表
     */
    List<Course> listAllCourses();

    /**
     * 根据ID获取课程信息
     *
     * @param courseId 课程ID
     * @return 课程信息
     */
    Course getCourseById(Long courseId);

    /**
     * 根据课程编号获取课程信息
     *
     * @param courseNo 课程编号
     * @return 课程信息
     */
    Course getCourseByNo(String courseNo);

    /**
     * 新增课程
     *
     * @param course 课程信息
     * @return 是否成功
     */
    boolean addCourse(Course course);

    /**
     * 更新课程
     *
     * @param course 课程信息
     * @return 是否成功
     */
    boolean updateCourse(Course course);

    /**
     * 删除课程
     *
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean deleteCourse(Long courseId);

    /**
     * 批量删除课程
     *
     * @param courseIds 课程ID列表
     * @return 是否成功
     */
    boolean deleteCourses(List<Long> courseIds);

    /**
     * 根据学期获取课程列表
     *
     * @param semester 学期
     * @return 课程列表
     */
    List<Course> listCoursesBySemester(String semester);

    /**
     * 获取所有学期列表
     *
     * @return 学期列表
     */
    List<String> listAllSemesters();
}
