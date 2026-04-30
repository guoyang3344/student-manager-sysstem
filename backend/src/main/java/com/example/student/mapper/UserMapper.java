package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT u.*, r.role_name, r.role_code FROM `user` u LEFT JOIN `role` r ON u.role_id = r.id WHERE u.username = #{username}")
    User selectUserWithRoleByUsername(String username);

    @Select("SELECT u.*, r.role_name, r.role_code FROM `user` u LEFT JOIN `role` r ON u.role_id = r.id")
    List<User> selectAllUsersWithRole();
}
