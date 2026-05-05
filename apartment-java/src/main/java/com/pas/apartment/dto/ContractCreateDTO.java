package com.pas.apartment.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
/**
 * 合同创建DTO
 * 包含签订租赁合同所需的信息
 */
public class ContractCreateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    @NotNull(message = "开始日期不能为空")
    private Date startDate;

    @NotNull(message = "结束日期不能为空")
    private Date endDate;

    @NotNull(message = "月租金不能为空")
    private BigDecimal monthlyRent;

    @NotNull(message = "押金不能为空")
    private BigDecimal deposit;

    @NotNull(message = "支付方式不能为空")
    private String paymentType;

    private String remark;
}