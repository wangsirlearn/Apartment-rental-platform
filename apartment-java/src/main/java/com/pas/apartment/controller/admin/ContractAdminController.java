package com.pas.apartment.controller.admin;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.R;
import com.pas.apartment.entity.Contract;
import com.pas.apartment.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/contracts")
public class ContractAdminController {

    @Autowired
    private ContractService contractService;

    @GetMapping
    public R<PageResult<Contract>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        PageResult<Contract> result = contractService.getAdminList(page, pageSize, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<Contract> getDetail(@PathVariable Long id) {
        Contract contract = contractService.getById(id);
        return R.ok(contract);
    }

    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        contractService.adminConfirm(id);
        return R.ok();
    }

    @PutMapping("/{id}/terminate")
    public R<Void> terminate(@PathVariable Long id) {
        contractService.terminate(id);
        return R.ok();
    }
}