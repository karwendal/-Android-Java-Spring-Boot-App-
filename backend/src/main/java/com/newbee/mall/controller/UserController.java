package com.newbee.mall.controller;

import com.newbee.mall.model.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    // 模拟用户数据库
    private static final Map<String, Map<String, String>> USERS = new HashMap<>();
    private static final Map<String, String> TOKENS = new HashMap<>(); // token -> loginName
    private static final String VALID_TOKEN = "8ddcff3a80f4189ca1c9d4d902c3c909";

    static {
        // 预置用户
        Map<String, String> user1 = new HashMap<>();
        user1.put("loginName", "admin");
        user1.put("passwordMd5", "e10adc3949ba59abbe56e057f20f883e"); // 123456
        user1.put("nickName", "管理员");
        user1.put("introduceSign", "新蜂商城管理员");
        USERS.put("admin", user1);
        TOKENS.put(VALID_TOKEN, "admin");
    }

    @PostMapping("/login")
    public ApiResponse login(@RequestBody Map<String, String> body) {
        String loginName = body.get("loginName");
        String passwordMd5 = body.get("passwordMd5");

        if (loginName == null || loginName.trim().isEmpty()) {
            return ApiResponse.fail(500, "请输入正确的手机号！");
        }

        Map<String, String> user = USERS.get(loginName);
        if (user == null || !user.get("passwordMd5").equals(passwordMd5)) {
            return ApiResponse.fail(500, "用户名或密码错误！");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        TOKENS.put(token, loginName);
        return ApiResponse.success(token);
    }

    @PostMapping("/register")
    public ApiResponse register(@RequestBody Map<String, String> body) {
        String loginName = body.get("loginName");
        String password = body.get("password");

        if (loginName == null || loginName.trim().isEmpty()) {
            return ApiResponse.fail(500, "请输入正确的手机号！");
        }
        if (USERS.containsKey(loginName)) {
            return ApiResponse.fail(500, "用户已存在！");
        }

        Map<String, String> user = new HashMap<>();
        user.put("loginName", loginName);
        user.put("passwordMd5", password);
        user.put("nickName", loginName);
        user.put("introduceSign", "");
        USERS.put(loginName, user);
        return ApiResponse.success(new HashMap<>());
    }

    @PostMapping("/logout")
    public ApiResponse logout(@RequestHeader("token") String token) {
        TOKENS.remove(token);
        return ApiResponse.success();
    }

    @GetMapping("/info")
    public ApiResponse getInfo(@RequestHeader("token") String token) {
        String loginName = TOKENS.get(token);
        if (loginName == null) return ApiResponse.unauthorized();

        Map<String, String> user = USERS.get(loginName);
        Map<String, String> info = new HashMap<>();
        info.put("loginName", user.get("loginName"));
        info.put("nickName", user.getOrDefault("nickName", loginName));
        info.put("introduceSign", user.getOrDefault("introduceSign", ""));
        return ApiResponse.success(info);
    }

    @PutMapping("/info")
    public ApiResponse updateInfo(@RequestHeader("token") String token, @RequestBody Map<String, String> body) {
        String loginName = TOKENS.get(token);
        if (loginName == null) return ApiResponse.unauthorized();

        Map<String, String> user = USERS.get(loginName);
        if (body.containsKey("nickName")) user.put("nickName", body.get("nickName"));
        if (body.containsKey("introduceSign")) user.put("introduceSign", body.get("introduceSign"));
        if (body.containsKey("passwordMd5")) user.put("passwordMd5", body.get("passwordMd5"));
        return ApiResponse.success(new HashMap<>());
    }
}
