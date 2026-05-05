package com.pas.apartment.controller.admin;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.R;
import com.pas.apartment.entity.Appointment;
import com.pas.apartment.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/appointments")
public class AppointmentAdminController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public R<PageResult<Appointment>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        PageResult<Appointment> result = appointmentService.getAdminList(page, pageSize, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<Appointment> getDetail(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        return R.ok(appointment);
    }

    @PutMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return R.ok();
    }

    @PutMapping("/{id}/complete")
    public R<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id);
        return R.ok();
    }

    @PutMapping("/{id}/reject")
    public R<Void> reject(@PathVariable Long id) {
        appointmentService.reject(id);
        return R.ok();
    }
}