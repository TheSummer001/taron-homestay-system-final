package com.toran.homestay.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.toran.homestay.entity.DTO.HomestayQueryDTO;
import com.toran.homestay.entity.Homestay;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:34
 * 描述:
 */


public interface IHomestayService extends IService<Homestay> {
    /**
     * 查找民宿列表，支持分页和多条件筛选
     */
    Page<Homestay> getHomestayList(HomestayQueryDTO queryDTO);

    /**
     * 获取民宿详情及其房间类型
     */
    Homestay getHomestayDetailWithRooms(Long id);
}