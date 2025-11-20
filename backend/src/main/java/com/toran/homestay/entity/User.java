package com.toran.homestay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.io.Serializable;

@Data
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户名（登录名） */
    private String username;

    /** 密码（加密存储） */
    private String password;

    /** 邮箱（注册使用） */
    private String email;

    /** 昵称 */
    private String nickname;

    // 实际项目中可能还会有创建时间、更新时间等字段
}