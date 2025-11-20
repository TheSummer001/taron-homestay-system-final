package com.toran.homestay.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.toran.homestay.entity.RoomType;

import java.util.List;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:37
 * 描述:
 */


public interface IRoomTypeService extends IService<RoomType> {
    /**
     * 根据民宿ID获取所有房间类型
     */
    List<RoomType> getRoomsByHomestayId(Long homestayId);
}