package com.toran.homestay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toran.homestay.entity.RoomType;
import com.toran.homestay.mapper.RoomTypeMapper;
import com.toran.homestay.service.IRoomTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:37
 * 描述:
 */


@Service
public class RoomTypeServiceImpl extends ServiceImpl<RoomTypeMapper, RoomType> implements IRoomTypeService {

    @Override
    public List<RoomType> getRoomsByHomestayId(Long homestayId) {
        LambdaQueryWrapper<RoomType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomType::getHomestayId, homestayId);
        // 直接使用 ServiceImpl 继承的 baseMapper 进行查询
        return this.list(wrapper);
    }
}