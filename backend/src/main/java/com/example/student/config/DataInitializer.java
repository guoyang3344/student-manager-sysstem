package com.example.student.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.student.entity.Role;
import com.example.student.entity.User;
import com.example.student.mapper.RoleMapper;
import com.example.student.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("开始初始化数据...");
        initRoles();
        initAdmin();
        log.info("数据初始化完成");
    }

    private void initRoles() {
        List<Role> existRoles = roleMapper.selectList(null);
        if (existRoles != null && !existRoles.isEmpty()) {
            log.info("角色数据已存在，跳过初始化");
            return;
        }

        List<Role> roles = Arrays.asList(
                createRole("超级管理员", "ADMIN", "系统管理员，拥有所有权限"),
                createRole("教师", "TEACHER", "教师角色，可以录入成绩"),
                createRole("学生", "STUDENT", "学生角色，可以查询成绩")
        );

        for (Role role : roles) {
            roleMapper.insert(role);
        }
        log.info("角色初始化完成");
    }

    private Role createRole(String name, String code, String description) {
        Role role = new Role();
        role.setRoleName(name);
        role.setRoleCode(code);
        role.setDescription(description);
        role.setStatus(1);
        return role;
    }

    private void initAdmin() {
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(Role::getRoleCode, "ADMIN");
        Role adminRole = roleMapper.selectOne(roleWrapper);

        if (adminRole == null) {
            log.warn("未找到管理员角色，跳过管理员初始化");
            return;
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "admin");
        User existAdmin = userMapper.selectOne(wrapper);

        String encodedPassword = passwordEncoder.encode("123456");

        if (existAdmin == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(encodedPassword);
            admin.setName("管理员");
            admin.setRoleId(adminRole.getId());
            admin.setStatus(1);

            userMapper.insert(admin);
            log.info("管理员账号初始化完成，用户名: admin, 密码: 123456");
        } else {
            existAdmin.setPassword(encodedPassword);
            existAdmin.setRoleId(adminRole.getId());
            existAdmin.setStatus(1);
            userMapper.updateById(existAdmin);
            log.info("管理员账号已更新，密码已重置为: 123456");
        }
    }
}
