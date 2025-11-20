package com.toran.homestay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class Homestay implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 民宿名称 */
    private String name;

    /** 地址/位置 */
    private String location;

    /** 详细描述 */
    private String description;

    /** 评分 */
    private BigDecimal rating;

    /** 最低价格 */
    private BigDecimal minPrice;

    /** 民宿封面图 URL (新增字段) */
    private String imageUrl;

    // 关联属性：房型列表
    @TableField(exist = false)
    private List<RoomType> roomTypes;
}