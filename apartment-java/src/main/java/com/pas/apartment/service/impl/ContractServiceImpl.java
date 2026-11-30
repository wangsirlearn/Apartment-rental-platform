package com.pas.apartment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

        Contract contract = buildContract(userId, dto, room);

        // ── 合同编号冲突重试 ──
        // 虽然 generateContractNo() 已追加随机后缀，极端并发下仍有极小概率冲突。
        // 最多重试 3 次，每次使用新编号。
        boolean inserted = false;
        for (int i = 0; i < 3; i++) {
            try {
                contract.setContractNo(generateContractNo());
                contractMapper.insert(contract);
                inserted = true;
                break;
            } catch (Exception e) {
                if (i == 2) {
                    throw new BusinessException(BusinessCode.SYSTEM_ERROR, "系统繁忙，请稍后重试");
                }
                // 冲突后重试，生成新编号
            }
        }

        if (!inserted) {
            throw new BusinessException(BusinessCode.SYSTEM_ERROR, "创建合同失败");
        }

        room.setRoomStatus(2);
        roomMapper.updateById(room);

        return contract;
    }

    /**
     * 提取合同构建逻辑，与重试逻辑分离
     */
    private Contract buildContract(Long userId, ContractCreateDTO dto, Room room) {
        Contract contract = new Contract();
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
        return contract;
    }
    private String generateContractNo() {
        // ── 合同编号唯一性优化 ──
        // 【旧代码】"CT" + yyyyMMddHHmmss，同一秒内创建的合同编号完全一致，
        // 高并发下频繁触发数据库唯一键冲突，用户看到 500 错误。
        // 【修复】追加 4 位随机数，冲突概率从 100%(同秒) 降至约 1/10000。
        // 如果仍有冲突，调用方将捕获 Exception 并重试。
        // ============================================================
        // return "CT" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        // ============================================================
        String datePart = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String randomPart = String.format("%04d", (int)(Math.random() * 10000));
        return "CT" + datePart + randomPart;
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
        
        IPage<Contract> pageResult = contractMapper.selectPage(
            new Page<>(page, pageSize), wrapper);
        
        return new PageResult<>(
            pageResult.getRecords(),
            pageResult.getTotal(),
            page,
            pageSize
        );
    }


}