package com.toran.homestay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toran.homestay.entity.DTO.HomestayQueryDTO;
import com.toran.homestay.entity.Homestay;
import com.toran.homestay.entity.RoomType;
import com.toran.homestay.mapper.HomestayMapper;
import com.toran.homestay.mapper.RoomTypeMapper;
import com.toran.homestay.service.IHomestayService;
import com.toran.homestay.service.IRoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:34
 * 描述:
 */


@Service
public class HomestayServiceImpl extends ServiceImpl<HomestayMapper, Homestay> implements IHomestayService {

    @Autowired
    private RoomTypeMapper roomTypeMapper;
    @Autowired
    private IRoomTypeService roomTypeService;

    @Override
    public Page<Homestay> getHomestayList(HomestayQueryDTO queryDTO) {
        Page<Homestay> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Homestay> wrapper = new LambdaQueryWrapper<>();

        // 1. 目的地筛选
        if (StringUtils.hasText(queryDTO.getDestination())) {
            wrapper.eq(Homestay::getLocation, queryDTO.getDestination());
        }

        // 2. 关键字筛选 (模糊匹配名称或地址)
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Homestay::getName, queryDTO.getKeyword())
                    .or()
                    .like(Homestay::getLocation, queryDTO.getKeyword()));
        }

        // 3. 房间数量筛选 (这是一个复杂查询，通常通过 JOIN 或子查询实现，
        //    此处我们先筛选出满足基本条件的 Homestay，然后留给前端处理库存复杂逻辑，
        //    或在 service 层中进行二次过滤，为了简化，我们先不做严格库存筛选)
        // 实际应用中，还需要考虑 checkInDate 和 durationDays 来检查特定日期的库存

        // 4. 按最低价格排序 (MinPrice 排序，帮助用户查看)
        wrapper.orderByAsc(Homestay::getMinPrice);

        return this.page(page, wrapper);
    }

    @Override
    public Homestay getHomestayDetailWithRooms(Long id) {
        // 1. 获取民宿基本信息
        Homestay homestay = this.getById(id);
        if (homestay == null) {
            return null;
        }

        // 2. 获取该民宿下的所有房间类型 (通过新注入的 Service 实现)
        List<RoomType> roomTypes = roomTypeService.getRoomsByHomestayId(id);

        // 3. 将房间信息附加到 Homestay 对象 (前提是 Homestay 实体已添加 roomTypes 字段)
        homestay.setRoomTypes(roomTypes);
        return homestay;
    }
}