package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
        BeanUtils.copyProperties(dto, appointment);  // 自动复制同名字段
        appointment.setUserId(userId);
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

        // ── 乐观锁并发控制 ──
        // 【旧代码】先读状态再 setStatus(3) + updateById()，在多线程并发下：
        //   线程1: select → status=0 → 通过 → update
        //   线程2:                → select → status=0(脏读) → 通过 → update
        // 导致同一预约被取消多次。
        // 【修复】在 UPDATE 的 WHERE 条件中加上 status=#{oldStatus}，
        // 只有状态未被修改时才更新成功，影响行数为 0 时抛异常重试。
        // ============================================================
        // appointment.setStatus(3);
        // appointment.setUpdateTime(new Date());
        // appointmentMapper.updateById(appointment);
        // ============================================================

        /**
         * 乐观锁不需要额外工具，核心就是 SQL 的 WHERE 条件
         */
        int affected = appointmentMapper.update(
                null,
                new LambdaUpdateWrapper<Appointment>()
                        .set(Appointment::getStatus, 3)
                        .set(Appointment::getUpdateTime, new Date())
                        .eq(Appointment::getId, id)
                        .eq(Appointment::getStatus, appointment.getStatus())  // 乐观锁条件
        );
        /**
         * 处理冲突的方法：
         * 策略 做法 适用场景 
         * 当前做法：直接报错 抛异常，提示用户刷新 大多数业务场景（简单可靠） 
         * 重试 自动重新查询+重试 幂等性操作 
         * 合并 检测到冲突后用新值覆盖 允许"最后写入生效"的场景
         */
        if (affected == 0) {
            throw new BusinessException(BusinessCode.APPOINTMENT_CANNOT_CANCEL, "操作失败，预约状态已变更，请刷新后重试");
        }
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
        
        IPage<Appointment> pageResult = appointmentMapper.selectPage(
            new Page<>(page, pageSize), wrapper);
        
        return new PageResult<>(
            pageResult.getRecords(),
            pageResult.getTotal(),
            page,
            pageSize
        );
    }
}