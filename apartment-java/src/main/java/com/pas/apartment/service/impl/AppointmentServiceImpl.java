package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pas.apartment.common.BusinessException;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.NotFoundException;
import com.pas.apartment.constant.BusinessCode;
import com.pas.apartment.dto.AppointmentCreateDTO;
import com.pas.apartment.entity.Appointment;
import com.pas.apartment.mapper.AppointmentMapper;
import com.pas.apartment.service.AppointmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 预约看房Service实现类
 * 负责预约看房业务的业务逻辑
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Override
    @Transactional
    public Appointment create(Long userId, AppointmentCreateDTO dto) {
        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setRoomId(dto.getRoomId());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setContactName(dto.getContactName());
        appointment.setContactPhone(dto.getContactPhone());
        appointment.setRemark(dto.getRemark());
        appointment.setStatus(0);
        appointment.setCreateTime(new Date());
        appointmentMapper.insert(appointment);
        return appointment;
    }

    @Override
    public List<Appointment> getUserAppointments(Long userId) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, userId)
                .orderByDesc(Appointment::getCreateTime);
        return appointmentMapper.selectList(wrapper);
    }

    @Override
    public Appointment getById(Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new NotFoundException("预约不存在");
        }
        return appointment;
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long id) {
        Appointment appointment = getById(id);
        if (!appointment.getUserId().equals(userId)) {
            throw new BusinessException(BusinessCode.FORBIDDEN, "无权操作");
        }
        if (appointment.getStatus() == 2 || appointment.getStatus() == 3) {
            throw new BusinessException(BusinessCode.APPOINTMENT_CANNOT_CANCEL, "预约无法取消");
        }
        appointment.setStatus(3);
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
    }

    @Override
    @Transactional
    public void confirm(Long id) {
        Appointment appointment = getById(id);
        appointment.setStatus(1);
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
    }

    @Override
    @Transactional
    public void complete(Long id) {
        Appointment appointment = getById(id);
        appointment.setStatus(2);
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
    }

    @Override
    @Transactional
    public void reject(Long id) {
        Appointment appointment = getById(id);
        appointment.setStatus(3);
        appointment.setUpdateTime(new Date());
        appointmentMapper.updateById(appointment);
    }

    @Override
    public PageResult<Appointment> getAdminList(int page, int pageSize, Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime);
        
        com.baomidou.mybatisplus.core.metadata.IPage<Appointment> pageResult = appointmentMapper.selectPage(
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize), wrapper);
        
        return new PageResult<>(
            pageResult.getRecords(),
            pageResult.getTotal(),
            page,
            pageSize
        );
    }
}