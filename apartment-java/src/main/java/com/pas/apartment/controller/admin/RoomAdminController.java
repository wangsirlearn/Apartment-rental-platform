package com.pas.apartment.controller.admin;

import com.pas.apartment.common.R;
import com.pas.apartment.entity.Room;
import com.pas.apartment.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/rooms")
public class RoomAdminController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(roomService.getAdminList(page, pageSize));
    }

    @PostMapping
    public R<Room> create(@RequestBody Room room) {
        return R.ok(roomService.create(room));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Room room) {
        room.setId(id);
        roomService.update(room);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        roomService.updateStatus(id, status);
        return R.ok();
    }
}