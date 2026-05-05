package com.pas.apartment.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class RoomVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long apartmentId;

    private String apartmentName;

    private String roomNumber;

    private Integer floor;

    private String roomType;

    private String orientation;

    private BigDecimal area;

    private BigDecimal rent;

    private BigDecimal deposit;

    private String paymentType;

    private Integer roomStatus;

    private String description;

    private String detailImages;

    private List<String> facilities;

    private Date createTime;

    private Date updateTime;
}