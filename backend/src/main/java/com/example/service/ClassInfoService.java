package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.ClassInfo;

import java.util.List;

/**
 * 班级服务接口
 */
public interface ClassInfoService extends IService<ClassInfo> {

    /**
     * 分页查询班级列表
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param className 班级名称（可选）
     * @param major     专业（可选）
     * @return 分页结果
     */
    Page<ClassInfo> listClasses(Integer pageNum, Integer pageSize, String className, String major);

    /**
     * 获取所有班级列表
     *
     * @return 班级列表
     */
    List<ClassInfo> listAllClasses();

    /**
     * 根据ID获取班级信息
     *
     * @param classId 班级ID
     * @return 班级信息
     */
    ClassInfo getClassById(Long classId);

    /**
     * 新增班级
     *
     * @param classInfo 班级信息
     * @return 是否成功
     */
    boolean addClass(ClassInfo classInfo);

    /**
     * 更新班级
     *
     * @param classInfo 班级信息
     * @return 是否成功
     */
    boolean updateClass(ClassInfo classInfo);

    /**
     * 删除班级
     *
     * @param classId 班级ID
     * @return 是否成功
     */
    boolean deleteClass(Long classId);

    /**
     * 批量删除班级
     *
     * @param classIds 班级ID列表
     * @return 是否成功
     */
    boolean deleteClasses(List<Long> classIds);
}
