package com.pas.apartment.controller.favorite;

import com.pas.apartment.common.R;
import com.pas.apartment.service.FavoriteService;
import com.pas.apartment.vo.RoomVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping
    public R<List<RoomVO>> getMyFavorites(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<RoomVO> favorites = favoriteService.getUserFavorites(userId);
        return R.ok(favorites);
    }

    @PostMapping("/{roomId}")
    public R<Void> add(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.add(userId, roomId);
        return R.ok();
    }

    @DeleteMapping("/{roomId}")
    public R<Void> remove(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.remove(userId, roomId);
        return R.ok();
    }

    @GetMapping("/{roomId}/check")
    public R<Boolean> check(@PathVariable Long roomId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean favorited = favoriteService.isFavorited(userId, roomId);
        return R.ok(favorited);
    }
}