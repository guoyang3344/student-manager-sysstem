package com.example.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student.common.Result;
import com.example.student.entity.Role;
import com.example.student.entity.User;
import com.example.student.mapper.RoleMapper;
import com.example.student.mapper.UserMapper;
import com.example.student.service.UserService;
import com.example.student.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }

    @Override
    public User getUserWithRoleByUsername(String username) {
        return baseMapper.selectUserWithRoleByUsername(username);
    }

    @Override
    public Page<User> pageWithRole(Page<User> page, String name, String roleCode) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(User::getName, name).or().like(User::getUsername, name);
        }
        if (StringUtils.hasText(roleCode)) {
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(Role::getRoleCode, roleCode);
            Role role = roleMapper.selectOne(roleWrapper);
            if (role != null) {
                wrapper.eq(User::getRoleId, role.getId());
            }
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> resultPage = this.page(page, wrapper);

        List<User> users = resultPage.getRecords();
        for (User user : users) {
            Role role = roleMapper.selectById(user.getRoleId());
            if (role != null) {
                user.setRoleName(role.getRoleName());
                user.setRoleCode(role.getRoleCode());
            }
        }
        resultPage.setRecords(users);
        return resultPage;
    }

    @Override
    public Result<String> login(String username, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            User user = getUserWithRoleByUsername(username);

            String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleCode());

            return Result.success("登录成功", token);
        } catch (Exception e) {
            return Result.error("用户名或密码错误");
        }
    }

    @Override
    public Result<User> getCurrentUserInfo(String token) {
        try {
            String username = jwtUtils.getUsernameFromToken(token);
            User user = getUserWithRoleByUsername(username);
            if (user != null) {
                user.setPassword(null);
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败");
        }
    }
}
