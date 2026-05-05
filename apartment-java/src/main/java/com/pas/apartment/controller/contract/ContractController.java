package com.pas.apartment.controller.contract;

import com.pas.apartment.common.R;
import com.pas.apartment.dto.ContractCreateDTO;
import com.pas.apartment.entity.Contract;
import com.pas.apartment.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/contracts")
@Validated
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping
    public R<List<Contract>> getMyContracts(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Contract> contracts = contractService.getUserContracts(userId);
        return R.ok(contracts);
    }

    @PostMapping
    public R<Contract> create(@Valid @RequestBody ContractCreateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Contract contract = contractService.create(userId, dto);
        return R.ok(contract);
    }

    @GetMapping("/{id}")
    public R<Contract> getDetail(@PathVariable Long id) {
        Contract contract = contractService.getById(id);
        return R.ok(contract);
    }
}