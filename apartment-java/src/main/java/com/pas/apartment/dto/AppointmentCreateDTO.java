package com.pas.apartment.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
/**
 * 预约创建DTO
 * 包含预约看房所需的信息
 */
public class AppointmentCreateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    @NotNull(message = "预约时间不能为空")
    /**
     * @NotNull：规定这个字段必须传值，不能为 null；
     * message：参数不合法时，返回给前端的中文提示；
     * 作用：后端自动校验前端参数，不用手写 if(appointmentTime == null) 判空代码，简化开发、保证数据安全
     */
    private Date appointmentTime;

    private String contactName;
    private String contactPhone;
    private String remark;
}