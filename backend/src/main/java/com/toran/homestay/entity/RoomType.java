package com.toran.homestay.entity;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:31
 * 描述:
 */

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RoomType implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 外键，关联 homestay */
    private Long homestayId;

    /** 房间类型名称 */
    private String name;

    /** 房间单价 */
    private BigDecimal price;

    /** 最大入住人数 */
    private Integer capacity;

    /** 剩余房间数量（库存） */
    private Integer stock;
}
