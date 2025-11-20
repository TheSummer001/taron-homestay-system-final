package com.toran.homestay.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.toran.homestay.entity.User;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:25
 * 描述:
 */


public interface IUserService extends IService<User> {

    /** 检查用户名是否存在 */
    boolean checkUsernameExists(String username);

    /** 登录验证 */
    User login(String username, String password);
}
