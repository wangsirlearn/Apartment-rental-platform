package com.pas.apartment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 租赁合同实体类
 * 对应数据库表：t_contract
 *
 */
@Data
@TableName("t_contract")
public class Contract implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 合同ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 合同编号（系统生成唯一） */
    private String contractNo;

    /** 租客用户ID */
    private Long userId;

    /** 租赁房间ID */
    private Long roomId;

    /** 租期开始日期 */
    private Date startDate;

    /** 租期结束日期 */
    private Date endDate;

    /** 月租金 */
    private BigDecimal monthlyRent;

    /** 押金 */
    private BigDecimal deposit;

    /** 支付方式 */
    private String paymentType;

    /** 合同总金额 */
    private BigDecimal totalAmount;

    /** 签约日期 */
    private Date signDate;

    /** 合同状态：0-待审核, 1-生效中, 2-已到期, 3-已解约 */
    private Integer status;

    /** 备注信息 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}