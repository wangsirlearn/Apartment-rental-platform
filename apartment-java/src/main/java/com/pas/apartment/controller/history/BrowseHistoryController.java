package com.pas.apartment.controller.history;

import com.pas.apartment.common.R;
import com.pas.apartment.service.BrowseHistoryService;
import com.pas.apartment.vo.RoomVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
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
            return R.ok("用户未登录", Collections.emptyList());
        }
        List<RoomVO> history = browseHistoryService.getUserHistory(userId, page, pageSize);
        return R.ok("获取成功", history);
        /// 将Java对象使用Jackson转化为json字符串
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
        // 如果用户未登录，直接返回成功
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