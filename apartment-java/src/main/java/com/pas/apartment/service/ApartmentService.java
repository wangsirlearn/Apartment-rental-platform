package com.pas.apartment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pas.apartment.entity.Apartment;

public interface ApartmentService {

    IPage<Apartment> getList(int page, int pageSize);

    Apartment create(Apartment apartment);

    Apartment update(Apartment apartment);

    void delete(Long id);
}