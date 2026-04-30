package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.ClassInfo;
import com.example.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器
 */
@RestController
@RequestMapping("/api/class")
@CrossOrigin(origins = "*")
public class ClassInfoController {

    @Autowired
    private ClassInfoService classInfoService;

    /**
     * 分页查询班级列表
     */
    @GetMapping("/list")
    public Result<Page<ClassInfo>> listClasses(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String major) {
        Page<ClassInfo> page = classInfoService.listClasses(pageNum, pageSize, className, major);
        return Result.success(page);
    }

    /**
     * 获取所有班级列表
     */
    @GetMapping("/all")
    public Result<List<ClassInfo>> listAllClasses() {
        List<ClassInfo> classes = classInfoService.listAllClasses();
        return Result.success(classes);
    }

    /**
     * 根据ID获取班级信息
     */
    @GetMapping("/{id}")
    public Result<ClassInfo> getClassById(@PathVariable Long id) {
        ClassInfo classInfo = classInfoService.getClassById(id);
        if (classInfo == null) {
            return Result.error("班级不存在");
        }
        return Result.success(classInfo);
    }

    /**
     * 新增班级
     */
    @PostMapping("/add")
    public Result<Boolean> addClass(@RequestBody ClassInfo classInfo) {
        boolean result = classInfoService.addClass(classInfo);
        if (result) {
            return Result.success("新增成功", true);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新班级
     */
    @PutMapping("/update")
    public Result<Boolean> updateClass(@RequestBody ClassInfo classInfo) {
        boolean result = classInfoService.updateClass(classInfo);
        if (result) {
            return Result.success("更新成功", true);
        }
        return Result.error("更新失败");
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteClass(@PathVariable Long id) {
        boolean result = classInfoService.deleteClass(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除班级
     */
    @DeleteMapping("/deleteBatch")
    public Result<Boolean> deleteClasses(@RequestBody List<Long> ids) {
        boolean result = classInfoService.deleteClasses(ids);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}
