package com.toran.homestay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:40
 * 描述:
 */


@Data
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 外键，关联 user (预订用户) */
    private Long userId;

    /** 外键，关联 room_type */
    private Long roomTypeId;

    /** 民宿名称（冗余存储） */
    private String homestayName;

    /** 房间类型名称（冗余存储） */
    private String roomName;

    /** 入住日期 */
    private LocalDate checkInDate;

    /** 入住天数 */
    private Integer durationDays;

    /** 预订房间数量 */
    private Integer roomCount;

    /** 入住人姓名 */
    private String guestName;

    /** 联系电话 */
    private String contactPhone;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 订单状态 (PENDING, CONFIRMED, CANCELLED) */
    private String status;

    /** 订单创建时间 */
    private LocalDateTime createTime;
}