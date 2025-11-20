package com.toran.homestay.mapper;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:25
 * 描述:
 */

import com.toran.homestay.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // MyBatis-Plus 提供了基础的 CRUD 方法，无需额外编写 SQL
}