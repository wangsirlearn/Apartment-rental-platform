package com.pas.apartment.controller.admin;

import com.pas.apartment.common.R;
import com.pas.apartment.entity.Apartment;
import com.pas.apartment.service.ApartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/apartments")
public class ApartmentAdminController {

    @Autowired
    private ApartmentService apartmentService;

    /**
     *
     * 作用：将 URL 中的参数映射到方法参数
     * 用法	说明
     * @RequestParam 接收 URL 中的 ?apartmentId=1
     * required = false	参数可选，不传也不会报错
     * defaultValue = "1"	默认值，当不传时使用
     * @param page
     * @param pageSize
     * @return
     */
    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(apartmentService.getList(page, pageSize));
        // 返回的是 IPage<Apartment> 类型，包含分页信息和数据
    }

    /**
     * @RequestBody - 接收请求体
     *
     * @PostMapping("/login")
     *
     * 作用：将 JSON 请求体映射为 Java 对象
     * 请求：
     * POST /login
     * Content-Type: application/json
     * {
     *   "phone": "13800138000",
     *   "password": "123456"
     * }
     * 映射：JSON 自动转为 LoginDTO 对象
     * @param apartment
     * @return
     */
    @PostMapping
    public R<Apartment> create(@RequestBody Apartment apartment) {
        return R.ok(apartmentService.create(apartment));
    }

    /**
     * @PathVariable - 获取路径参数
     *
     * @GetMapping("/{id}")
     *
     * 作用：获取 URL 路径中的变量
     * 请求示例：
     * GET /rooms/123
     * 映射：URL 中的 123 会传给 id 参数
     * @param id
     * @param apartment
     * @return
     */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Apartment apartment) {
        apartment.setId(id);
        apartmentService.update(apartment);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        apartmentService.delete(id);
        return R.ok();
    }

    /**
     * @RequestHeader - 获取请求头
     * public R<Void> test(@RequestHeader("Authorization") String token)
     * 作用：获取 HTTP 请求头中的值
     * ---
     * @CookieValue - 获取 Cookie
     * public R<Void> test(@CookieValue("JSESSIONID") String sessionId)
     * 作用：获取 Cookie 中的值
     */
}