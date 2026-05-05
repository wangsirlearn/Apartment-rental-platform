package com.pas.apartment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 房间实体类
 * 对应数据库表：t_room
 *
 */
@Data
@TableName("t_room")
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 房间ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属公寓ID */
    private Long apartmentId;

    /** 房间号（如：101、A201） */
    private String roomNumber;

    /** 楼层 */
    private Integer floor;

    /** 户型（如：2室1厅、1室0厅） */
    private String roomType;

    /** 朝向（如：南、北、南北通透） */
    private String orientation;

    /** 面积（平方米） */
    private BigDecimal area;

    /** 月租金（元） */
    private BigDecimal rent;

    /** 押金（元） */
    private BigDecimal deposit;

    /** 支付方式（押一付三、押一付六等） */
    private String paymentType;

    /** 房间状态：0-待出租, 1-已出租, 2-已预订 */
    private Integer roomStatus;

    /** 房间描述 */
    private String description;

    /** 详细图片URL（多张用逗号分隔） */
    private String detailImages;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 逻辑删除标记 */
    @TableLogic
    private Integer isDeleted;
}