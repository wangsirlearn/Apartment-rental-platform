package com.pas.apartment.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class FacilityVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String icon;
    private String category;
}