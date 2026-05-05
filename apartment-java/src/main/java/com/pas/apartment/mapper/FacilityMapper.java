package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pas.apartment.entity.Facility;
import org.apache.ibatis.annotations.Mapper;

/**
 *
 * 预留Mapper接口
 * 设施数据访问层Mapper
 */
@Mapper
public interface FacilityMapper extends BaseMapper<Facility> {
}