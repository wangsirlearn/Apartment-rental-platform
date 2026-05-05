package com.pas.apartment.controller.room;

import com.pas.apartment.common.PageResult;
import com.pas.apartment.common.R;
import com.pas.apartment.service.RoomService;
import com.pas.apartment.vo.RoomDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 房间/房源Controller
 * 提供房源相关的RESTful接口
 * 
 * 接口说明：
 * - GET /rooms - 获取房源列表（支持筛选、排序、分页）
 * - GET /rooms/{id} - 获取房源详情（自动记录浏览历史）
 * - GET /rooms/recommend - 获取推荐房源
 * - POST /rooms/{id}/favorite - 添加收藏
 * - DELETE /rooms/{id}/favorite - 取消收藏
 * 
 * @author Pas
 * @since 2023-01
 */
@RestController
@RequestMapping("/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    /**
     * 获取房源列表
     * 支持按区域、租金范围、户型、关键词筛选，支持排序和分页
     * 
     * @param apartmentId 公寓ID（区域筛选）
     * @param minRent 最低租金
     * @param maxRent 最高租金
     * @param roomType 户型筛选
     * @param keyword 关键词搜索
     * @param sortField 排序字段（rent/area）
     * @param sortOrder 排序方式（asc/desc）
     * @param page 页码
     * @param pageSize 每页数量
     * @return 分页后的房源列表
     */
    @GetMapping
    public R<PageResult<RoomDetailVO>> getRooms(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Double minRent,
            @RequestParam(required = false) Double maxRent,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<RoomDetailVO> result = roomService.getRoomList(apartmentId, minRent, maxRent, roomType, keyword, sortField, sortOrder, page, pageSize);
        return R.ok(result);
    }

    /**
     * 获取房源详情
     * 登录用户查看详情会自动记录浏览历史
     * 
     * @param id 房源ID
     * @param request HTTP请求（获取用户信息）
     * @return 房源详情
     */
    @GetMapping("/{id}")
    public R<RoomDetailVO> getRoomDetail(@PathVariable Long id, HttpServletRequest request) {
        // 获取用户ID（如果已登录）
        Long userId = (Long) request.getAttribute("userId");
        // 记录浏览历史
        if (userId != null) {
            roomService.addBrowseHistory(userId, id);
        }
        // 获取房源详情
        RoomDetailVO detail = roomService.getRoomDetail(id);
        return R.ok(detail);
    }

    /**
     * 获取推荐房源
     * 用于首页展示
     * 
     * @param limit 推荐数量（默认6）
     * @return 推荐房源列表
     */
    @GetMapping("/recommend")
    public R<List<RoomDetailVO>> getRecommendRooms(@RequestParam(defaultValue = "6") int limit) {
        List<RoomDetailVO> rooms = roomService.getRecommendRooms(limit);
        return R.ok(rooms);
    }

    /**
     * 添加收藏
     * 
     * @param id 房源ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/{id}/favorite")
    public R<Void> addFavorite(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        roomService.addFavorite(userId, id);
        return R.ok();
    }

    /**
     * 取消收藏
     * 
     * @param id 房源ID
     * @param request HTTP请求
     * @return 操作结果
     */
    @DeleteMapping("/{id}/favorite")
    public R<Void> removeFavorite(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        roomService.removeFavorite(userId, id);
        return R.ok();
    }
}