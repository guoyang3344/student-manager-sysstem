package com.example.student.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.student.common.Result;
import com.example.student.entity.Clazz;
import com.example.student.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class")
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<Clazz>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String major) {
        Page<Clazz> page = new Page<>(current, size);
        Page<Clazz> result = clazzService.pageWithStudentCount(page, className, grade, major);
        return Result.success(result);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Clazz>> list() {
        List<Clazz> classes = clazzService.listAllAvailable();
        return Result.success(classes);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Clazz> getById(@PathVariable Long id) {
        Clazz clazz = clazzService.getById(id);
        return Result.success(clazz);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Clazz> add(@RequestBody Clazz clazz) {
        clazz.setStatus(1);
        clazzService.save(clazz);
        return Result.success("添加成功", clazz);
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Clazz> update(@RequestBody Clazz clazz) {
        Clazz existClazz = clazzService.getById(clazz.getId());
        if (existClazz == null) {
            return Result.error("班级不存在");
        }
        clazzService.updateById(clazz);
        return Result.success("更新成功", clazz);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> delete(@PathVariable Long id) {
        Clazz clazz = clazzService.getById(id);
        if (clazz == null) {
            return Result.error("班级不存在");
        }
        clazzService.removeById(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/update-status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Clazz clazz = clazzService.getById(id);
        if (clazz == null) {
            return Result.error("班级不存在");
        }

        clazz.setStatus(status);
        clazzService.updateById(clazz);

        return Result.success("状态更新成功", null);
    }
}
