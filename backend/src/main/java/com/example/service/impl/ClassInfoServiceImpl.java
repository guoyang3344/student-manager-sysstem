package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.ClassInfo;
import com.example.mapper.ClassInfoMapper;
import com.example.service.ClassInfoService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级服务实现类
 */
@Service
public class ClassInfoServiceImpl extends ServiceImpl<ClassInfoMapper, ClassInfo> implements ClassInfoService {

    @Override
    public Page<ClassInfo> listClasses(Integer pageNum, Integer pageSize, String className, String major) {
        Page<ClassInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ClassInfo> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(className)) {
            queryWrapper.like(ClassInfo::getClassName, className);
        }
        if (StringUtils.isNotBlank(major)) {
            queryWrapper.like(ClassInfo::getMajor, major);
        }

        queryWrapper.orderByDesc(ClassInfo::getCreateTime);
        return this.page(page, queryWrapper);
    }

    @Override
    public List<ClassInfo> listAllClasses() {
        LambdaQueryWrapper<ClassInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(ClassInfo::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public ClassInfo getClassById(Long classId) {
        return this.getById(classId);
    }

    @Override
    public boolean addClass(ClassInfo classInfo) {
        return this.save(classInfo);
    }

    @Override
    public boolean updateClass(ClassInfo classInfo) {
        return this.updateById(classInfo);
    }

    @Override
    public boolean deleteClass(Long classId) {
        return this.removeById(classId);
    }

    @Override
    public boolean deleteClasses(List<Long> classIds) {
        return this.removeByIds(classIds);
    }
}
