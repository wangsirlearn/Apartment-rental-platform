package com.pas.apartment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 预约看房实体类
 * 对应数据库表：t_appointment
 *
 */
@Data
@TableName("t_appointment")
public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 预约ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 预约用户ID */
    private Long userId;

    /** 预约房间ID */
    private Long roomId;

    /** 预约看房时间 */
    private Date appointmentTime;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 备注信息 */
    private String remark;

    /** 状态：0-待确认, 1-已确认, 2-已完成, 3-已取消 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}