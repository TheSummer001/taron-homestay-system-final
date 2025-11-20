package com.toran.homestay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.toran.homestay.entity.DTO.ReservationCreateDTO;
import com.toran.homestay.entity.Reservation;
import com.toran.homestay.entity.RoomType;
import com.toran.homestay.mapper.ReservationMapper;
import com.toran.homestay.service.IReservationService;
import com.toran.homestay.service.IRoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:41
 * 描述:
 */


@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements IReservationService {

    @Autowired
    private IRoomTypeService roomTypeService;

    // 假设 IHomestayService 已经被注入来获取民宿名称

    /**
     * 注意：实际项目中的库存管理应更复杂，需要按日期管理库存，
     * 此处为了遵循实训要求，我们仅对 RoomType 的总库存进行扣减。
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 启用事务管理
    public Reservation createReservation(ReservationCreateDTO createDTO, Long userId) throws Exception {

        // 1. 数据校验 (roomTypeId, roomCount, dates...)
        if (createDTO.getRoomCount() <= 0) {
            throw new IllegalArgumentException("预订房间数量必须大于0");
        }

        // 2. 获取房间信息并校验库存
        RoomType roomType = roomTypeService.getById(createDTO.getRoomTypeId());
        if (roomType == null) {
            throw new Exception("房间类型不存在");
        }

        if (roomType.getStock() < createDTO.getRoomCount()) {
            // 库存不足是核心业务异常
            throw new Exception("库存不足，无法完成预订。当前剩余：" + roomType.getStock());
        }

        // 3. 计算订单金额
        BigDecimal price = roomType.getPrice();
        int count = createDTO.getRoomCount();
        int days = createDTO.getDurationDays();
        // 总金额 = 单价 * 数量 * 天数
        BigDecimal totalAmount = price.multiply(new BigDecimal(count)).multiply(new BigDecimal(days));

        // 4. 创建订单实体
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setRoomTypeId(roomType.getId());
        reservation.setHomestayName("假装查询到的民宿名称"); // 实际需要调用 HomestayService 获取
        reservation.setRoomName(roomType.getName());
        reservation.setCheckInDate(createDTO.getCheckInDate());
        reservation.setDurationDays(days);
        reservation.setRoomCount(count);
        reservation.setGuestName(createDTO.getGuestName());
        reservation.setContactPhone(createDTO.getContactPhone());
        reservation.setTotalAmount(totalAmount);
        reservation.setStatus("CONFIRMED"); // 默认状态为已确认
        reservation.setCreateTime(LocalDateTime.now());

        // 5. 保存订单
        this.save(reservation);

        // 6. 扣减库存 (并发控制关键步骤)
        // 使用 Mybatis-Plus 的 update 语句实现原子操作，防止超卖
        LambdaUpdateWrapper<RoomType> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.setSql("stock = stock - " + count) // 自动进行减法操作
                .eq(RoomType::getId, roomType.getId())
                .ge(RoomType::getStock, count); // 乐观锁：再次确认库存大于等于要减的数量

        boolean stockUpdated = roomTypeService.update(updateWrapper);

        if (!stockUpdated) {
            // 如果更新失败 (ge 校验不通过，说明有并发超卖)，回滚整个事务
            throw new Exception("扣减库存失败，请重新尝试预订。");
        }

        return reservation;
    }

    /**
     * 【阶段 4】获取用户的历史订单列表
     */
    @Override
    public Page<Reservation> getUserReservations(Long userId, int pageNum, int pageSize) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();

        // 1. 只查询当前用户的订单
        wrapper.eq(Reservation::getUserId, userId);

        // 2. 排除已逻辑删除的订单 (如果需要，本例中不设置逻辑删除字段，直接查询所有)

        // 3. 按创建时间倒序排列
        wrapper.orderByDesc(Reservation::getCreateTime);

        return this.page(page, wrapper);
    }

    /**
     * 【阶段 4】取消订单（回滚库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long reservationId, Long userId) throws Exception {
        // 1. 查找订单并校验权限
        Reservation reservation = this.getById(reservationId);
        if (reservation == null) {
            throw new Exception("订单不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new Exception("无权操作此订单");
        }

        // 2. 校验订单状态
        if ("CANCELLED".equals(reservation.getStatus())) {
            throw new Exception("订单已取消，无需重复操作");
        }
        if (!"CONFIRMED".equals(reservation.getStatus()) && !"PENDING".equals(reservation.getStatus())) {
            // 假设只有 CONFIRMED/PENDING 状态可取消
            throw new Exception("当前订单状态不允许取消");
        }

        // 3. 更新订单状态为 CANCELLED
        reservation.setStatus("CANCELLED");
        this.updateById(reservation);

        // 4. 回滚库存 (核心操作)
        Long roomTypeId = reservation.getRoomTypeId();
        Integer roomCount = reservation.getRoomCount();

        LambdaUpdateWrapper<RoomType> updateWrapper = new LambdaUpdateWrapper<>();
        // 库存回滚：stock = stock + 预订房间数
        updateWrapper.setSql("stock = stock + " + roomCount)
                .eq(RoomType::getId, roomTypeId);

        boolean stockUpdated = roomTypeService.update(updateWrapper);

        if (!stockUpdated) {
            // 如果库存回滚失败，抛出异常回滚事务
            throw new Exception("库存回滚失败，请检查房间类型ID是否存在");
        }
    }

    /**
     * 【阶段 4】删除订单记录（逻辑删除，仅对用户隐藏）
     * 实际项目中，通常是逻辑删除或软删除。
     * 由于Reservation表没有逻辑删除字段，我们直接执行物理删除（注意：生产环境不推荐）。
     * 为了满足“删除订单记录”的需求，我们执行物理删除，但仅限于 CANCELLED 的订单。
     */
    @Override
    public boolean deleteReservation(Long reservationId, Long userId) {
        // 1. 查找订单并校验权限
        Reservation reservation = this.getById(reservationId);
        if (reservation == null) {
            return false;
        }
        if (!reservation.getUserId().equals(userId)) {
            return false; // 无权操作
        }

        // 2. 校验订单状态：只允许删除已取消的订单（防止用户删除进行中的订单）
        if (!"CANCELLED".equals(reservation.getStatus())) {
            // 如果未取消，返回失败，不允许删除
            return false;
        }

        // 3. 执行物理删除
        return this.removeById(reservationId);
    }
}