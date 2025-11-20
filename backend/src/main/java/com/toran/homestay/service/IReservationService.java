package com.toran.homestay.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.toran.homestay.entity.DTO.ReservationCreateDTO;
import com.toran.homestay.entity.Reservation;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:41
 * 描述:
 */

public interface IReservationService extends IService<Reservation> {


    /**
     * 创建预约订单，并扣减房间库存
     * @param createDTO 订单创建请求数据
     * @param userId 当前预订用户ID
     * @return 创建成功的订单实体
     * @throws Exception 如果库存不足或数据校验失败
     */
    Reservation createReservation(ReservationCreateDTO createDTO, Long userId) throws Exception;

    /**
     * 【阶段 4】获取用户的历史订单列表（分页）
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页后的订单列表
     */
    Page<Reservation> getUserReservations(Long userId, int pageNum, int pageSize);

    /**
     * 【阶段 4】取消订单（回滚库存）
     * @param reservationId 订单ID
     * @param userId 操作用户ID
     * @throws Exception 如果订单状态不允许取消、或库存回滚失败
     */
    void cancelReservation(Long reservationId, Long userId) throws Exception;

    /**
     * 【阶段 4】删除订单记录（逻辑删除，或仅从用户界面移除）
     * @param reservationId 订单ID
     * @param userId 操作用户ID
     */
    boolean deleteReservation(Long reservationId, Long userId);

}