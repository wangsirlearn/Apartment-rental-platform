package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pas.apartment.common.BusinessException;
import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.NotFoundException;
import com.pas.apartment.constant.BusinessCode;
import com.pas.apartment.dto.ContractCreateDTO;
import com.pas.apartment.entity.Contract;
import com.pas.apartment.entity.Room;
import com.pas.apartment.mapper.ContractMapper;
import com.pas.apartment.mapper.RoomMapper;
import com.pas.apartment.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 租赁合同Service实现类
 * 负责租赁合同业务的业务逻辑
 */
@Service
public class ContractServiceImpl implements ContractService {

    @Autowired
    private ContractMapper contractMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Override
    @Transactional
    public Contract create(Long userId, ContractCreateDTO dto) {
        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new BusinessException(BusinessCode.ROOM_NOT_EXISTS, "房间不存在");
        }
        if (room.getRoomStatus() != 0) {
            throw new BusinessException(BusinessCode.ROOM_NOT_AVAILABLE, "房间不可出租");
        }

        Contract contract = new Contract();
        contract.setContractNo(generateContractNo());
        contract.setUserId(userId);
        contract.setRoomId(dto.getRoomId());
        contract.setStartDate(dto.getStartDate());
        contract.setEndDate(dto.getEndDate());
        contract.setMonthlyRent(dto.getMonthlyRent());
        contract.setDeposit(dto.getDeposit());
        contract.setPaymentType(dto.getPaymentType());
        contract.setTotalAmount(dto.getMonthlyRent().multiply(
                new java.math.BigDecimal((dto.getEndDate().getTime() - dto.getStartDate().getTime()) / (30L * 24 * 60 * 60 * 1000))));
        contract.setSignDate(new Date());
        contract.setStatus(0);
        contract.setRemark(dto.getRemark());
        contract.setCreateTime(new Date());
        contractMapper.insert(contract);

        room.setRoomStatus(2);
        roomMapper.updateById(room);

        return contract;
    }

    @Override
    public List<Contract> getUserContracts(Long userId) {
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getUserId, userId)
                .orderByDesc(Contract::getCreateTime);
        return contractMapper.selectList(wrapper);
    }

    @Override
    public Contract getById(Long id) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null) {
            throw new NotFoundException("合同不存在");
        }
        return contract;
    }

    @Override
    @Transactional
    public void confirm(Long id) {
        Contract contract = getById(id);
        contract.setStatus(1);
        contract.setUpdateTime(new Date());
        contractMapper.updateById(contract);
    }

    @Override
    @Transactional
    public void adminConfirm(Long id) {
        Contract contract = getById(id);
        contract.setStatus(1);
        contract.setUpdateTime(new Date());
        contractMapper.updateById(contract);
    }

    @Override
    @Transactional
    public void terminate(Long id) {
        Contract contract = getById(id);
        contract.setStatus(3);
        contract.setUpdateTime(new Date());
        contractMapper.updateById(contract);
    }

    @Override
    public PageResult<Contract> getAdminList(int page, int pageSize, Integer status) {
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, Contract::getStatus, status)
                .orderByDesc(Contract::getCreateTime);
        
        com.baomidou.mybatisplus.core.metadata.IPage<Contract> pageResult = contractMapper.selectPage(
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize), wrapper);
        
        return new PageResult<>(
            pageResult.getRecords(),
            pageResult.getTotal(),
            page,
            pageSize
        );
    }

    private String generateContractNo() {
        return "CT" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }
}