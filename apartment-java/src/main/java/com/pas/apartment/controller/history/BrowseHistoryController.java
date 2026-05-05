package com.pas.apartment.controller.history;

import com.pas.apartment.common.R;
import com.pas.apartment.service.BrowseHistoryService;
import com.pas.apartment.vo.RoomVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/history")
public class BrowseHistoryController {

    @Autowired
    private BrowseHistoryService browseHistoryService;

    @GetMapping
    public R<List<RoomVO>> getMyHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.ok(java.util.Collections.emptyList());
        }
        List<RoomVO> history = browseHistoryService.getUserHistory(userId, page, pageSize);
        return R.ok(history);
    }

    @PostMapping("/{roomId}")
    public R<Void> add(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.ok();
        }
        browseHistoryService.add(userId, roomId);
        return R.ok();
    }

    @DeleteMapping("/clear")
    public R<Void> clear(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.ok();
        }
        browseHistoryService.clear(userId);
        return R.ok();
    }

    @DeleteMapping("/{roomId}")
    public R<Void> remove(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.ok();
        }
        browseHistoryService.remove(userId, roomId);
        return R.ok();
    }
}