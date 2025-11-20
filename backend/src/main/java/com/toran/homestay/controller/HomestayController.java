package com.toran.homestay.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toran.homestay.common.R;
import com.toran.homestay.entity.DTO.HomestayQueryDTO;
import com.toran.homestay.entity.Homestay;
import com.toran.homestay.entity.RoomType;
import com.toran.homestay.service.IHomestayService;
import com.toran.homestay.service.IRoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:34
 * 描述:
 */


@RestController
@RequestMapping("/api/v1/homestays")
public class HomestayController {

    @Autowired
    private IHomestayService homestayService;

    @Autowired
    private IRoomTypeService roomTypeService; // 注入 RoomTypeService

    /**
     * 接口 1: 查找民宿列表 (分页和筛选)
     * GET /api/v1/homestays
     */
    @GetMapping
    public R<Page<Homestay>> listHomestays(HomestayQueryDTO queryDTO) {
        Page<Homestay> page = homestayService.getHomestayList(queryDTO);
        return R.success("获取民宿列表成功", page);
    }

    /**
     * 接口 2: 民宿详情 (包括房间类型)
     * GET /api/v1/homestays/{id}
     */
    @GetMapping("/{id}")
    public R<Homestay> getHomestayDetail(@PathVariable Long id) {
        Homestay homestay = homestayService.getHomestayDetailWithRooms(id);

        if (homestay == null) {
            return R.error(40401, "民宿不存在");
        }

        return R.success("获取民宿详情成功", homestay);
    }

    /**
     * 接口 3: 房间类型详情 (获取指定民宿下的所有房间类型)
     * GET /api/v1/homestays/{homestayId}/rooms
     *
     * 修正：通过调用 IRoomTypeService 实现业务逻辑，消除直接操作 Mapper 的假设。
     */
    @GetMapping("/{homestayId}/rooms")
    public R<List<RoomType>> getHomestayRooms(@PathVariable Long homestayId) {
        // 通过 Service 层获取房间类型列表
        List<RoomType> roomTypes = roomTypeService.getRoomsByHomestayId(homestayId);

        // 检查房间类型是否存在，虽然空列表也是有效结果，但最好对民宿本身进行校验
        if (roomTypes.isEmpty() && homestayService.getById(homestayId) == null) {
            return R.error(40402, "指定的民宿不存在");
        }

        return R.success("获取房间类型成功", roomTypes);
    }
}