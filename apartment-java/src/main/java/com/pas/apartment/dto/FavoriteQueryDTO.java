package com.pas.apartment.dto;

import lombok.Data;

import java.io.Serializable;


@Data
/**
 * 收藏查询DTO
 * 用于条件查询用户的收藏记录
 *
 * 预留部分字段，后续根据需求添加 来查询收藏记录
 */
public class FavoriteQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    
    private Long roomId;
    
    private Integer page = 1;
    
    private Integer pageSize = 20;
}