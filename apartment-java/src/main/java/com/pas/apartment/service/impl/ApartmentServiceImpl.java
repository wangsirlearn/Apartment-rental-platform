package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.entity.Apartment;
import com.pas.apartment.mapper.ApartmentMapper;
import com.pas.apartment.service.ApartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class ApartmentServiceImpl implements ApartmentService {

    @Autowired
    private ApartmentMapper apartmentMapper;

    @Override
    public IPage<Apartment> getList(int page, int pageSize) {
        Page<Apartment> pageParam = new Page<>(page, pageSize);
        return apartmentMapper.selectPage(pageParam, null);
        //IPage<T> selectPage(IPage<T> page, Wrapper<T> queryWrapper); wrapper 是查询条件，这里 null 表示不查询任何条件
    }

    @Override
    public Apartment create(Apartment apartment) {
        apartment.setCreateTime(new Date());
        apartmentMapper.insert(apartment);
        return apartment;
    }

    @Override
    public Apartment update(Apartment apartment) {
        apartment.setUpdateTime(new Date());
        apartmentMapper.updateById(apartment);
        return apartment;
    }

    @Override
    public void delete(Long id) {
        Apartment apartment = new Apartment();
        apartment.setId(id);
        apartment.setIsDeleted(1);
        apartmentMapper.updateById(apartment);
    }
}