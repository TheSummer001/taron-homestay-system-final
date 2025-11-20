package com.toran.homestay.service.impl;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:26
 * 描述:
 */




// UserServiceImpl.java
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toran.homestay.entity.User;
import com.toran.homestay.mapper.UserMapper;
import com.toran.homestay.service.IUserService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private PasswordEncoder passwordEncoder; // 用于密码加密和校验

    @Override
    public boolean checkUsernameExists(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.count(wrapper) > 0;
    }

    @Override
    public User login(String username, String password) {
        // 1. 根据用户名查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = this.getOne(wrapper);

        if (user == null) {
            return null; // 用户不存在
        }

        // 2. 校验密码
        // 实际项目中需要使用 Spring Security 的 PasswordEncoder 进行校验
        if (passwordEncoder.matches(password, user.getPassword())) {
            return user; // 密码匹配成功
        }

        return null; // 密码不正确
    }
}
