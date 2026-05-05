package com.pas.apartment.controller.appointment;

import com.pas.apartment.common.R;
import com.pas.apartment.dto.AppointmentCreateDTO;
import com.pas.apartment.entity.Appointment;
import com.pas.apartment.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/appointments")
@Validated
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public R<List<Appointment>> getMyAppointments(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Appointment> appointments = appointmentService.getUserAppointments(userId);
        return R.ok(appointments);
    }

    @PostMapping
    public R<Appointment> create(@Valid @RequestBody AppointmentCreateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Appointment appointment = appointmentService.create(userId, dto);
        return R.ok(appointment);
    }

    @DeleteMapping("/{id}")
    public R<Void> cancel(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        appointmentService.cancel(userId, id);
        return R.ok();
    }
}