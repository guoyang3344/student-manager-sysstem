package com.example.student.controller;

import com.example.student.common.Result;
import com.example.student.entity.User;
import com.example.student.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }

        Result<String> loginResult = userService.login(username, password);
        if (loginResult.getCode() != 200) {
            return Result.error(loginResult.getMessage());
        }

        String token = loginResult.getData();
        Result<User> userInfoResult = userService.getCurrentUserInfo(token);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", userInfoResult.getData());

        return Result.success("登录成功", result);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error("未登录或登录已过期");
        }

        String token = authorization.substring(7);
        return userService.getCurrentUserInfo(token);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功", null);
    }
}
