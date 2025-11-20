package com.toran.homestay.controller;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:27
 * 描述:
 */

import com.toran.homestay.common.R;
import com.toran.homestay.entity.User;
import com.toran.homestay.service.IUserService;
import com.toran.homestay.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private IUserService userService;
    @Autowired
    private JwtUtil jwtUtil; // 注入 JWT 工具类

    @Autowired
    private PasswordEncoder passwordEncoder; // 用于注册时加密密码

    /**
     * 接口 1: 用户登录
     * POST /api/v1/auth/login
     * 需要在请求体中接收 username 和 password
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody User loginUser) {
        User user = userService.login(loginUser.getUsername(), loginUser.getPassword());

        if (user != null) {
            // 2. 登录成功

            // 【修正：使用 JWT 生成 Token】
            String token = jwtUtil.generateToken(user.getId(), user.getUsername());

            Map<String, Object> result = new HashMap<>();
            result.put("token", token); // 返回真实的 JWT Token
            result.put("user_id", user.getId());
            result.put("nickname", user.getNickname());
            return R.success("登录成功", result);
        } else {
            // 3. 登录失败
            return R.error(40001, "用户名或密码错误");
        }
    }

    /**
     * 接口 2: 检查用户名是否存在 (注册第一步)
     * GET /api/v1/auth/check-username?username=test
     */
    @GetMapping("/check-username")
    public R<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        if (exists) {
            return R.error(40002, "该用户名已被占用");
        }
        return R.success("用户名可用", false); // 返回 false 表示用户名不存在，可用
    }

    /**
     * 接口 3: 用户注册 (注册第二步/第三步)
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public R<String> register(@RequestBody User user) {
        // 1. 简单校验：如果用户名或密码为空，则返回错误
        if (user.getUsername() == null || user.getPassword() == null) {
            return R.error(40003, "用户名和密码不能为空");
        }

        // 2. 检查用户名是否已存在（再次检查，防止并发问题）
        if (userService.checkUsernameExists(user.getUsername())) {
            return R.error(40002, "该用户名已被占用");
        }

        // 3. 对密码进行加密处理
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // 4. 保存用户
        boolean success = userService.save(user);

        if (success) {
            return R.success("注册成功", null);
        } else {
            return R.error(50000, "注册失败，请稍后重试");
        }
    }
}