package com.toran.homestay.entity.DTO;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:33
 * 描述:
 */


import lombok.Data;
import java.time.LocalDate;

@Data
public class HomestayQueryDTO {
    /** 当前页码 */
    private Integer pageNum = 1;

    /** 每页大小 */
    private Integer pageSize = 10;

    /** 目的地 (location) */
    private String destination;

    /** 入住时间 */
    private LocalDate checkInDate;

    /** 入住天数 (用于计算退房时间) */
    private Integer durationDays;

    /** 房间数 (对应 room_count，用于筛选库存) */
    private Integer roomCount;

    /** 关键字 (keyword，用于模糊匹配 name 或 location) */
    private String keyword;

    // 实际项目中还需考虑入住人数 capacity
}