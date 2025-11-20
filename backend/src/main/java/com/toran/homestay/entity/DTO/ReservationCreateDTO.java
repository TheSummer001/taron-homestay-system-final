package com.toran.homestay.entity.DTO;

import lombok.Data;

import java.time.LocalDate;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:41
 * 描述:
 */


@Data
public class ReservationCreateDTO {
    /** 房间类型ID */
    private Long roomTypeId;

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

    // 实际项目中应包含 userId，但可以从 Token 中获取
}
