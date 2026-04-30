package com.example.student.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student.common.Result;
import com.example.student.entity.User;

public interface UserService extends IService<User> {

    User getByUsername(String username);

    User getUserWithRoleByUsername(String username);

    Page<User> pageWithRole(Page<User> page, String name, String roleCode);

    Result<String> login(String username, String password);

    Result<User> getCurrentUserInfo(String token);
}
