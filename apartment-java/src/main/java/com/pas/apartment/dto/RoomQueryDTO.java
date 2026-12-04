package com.pas.apartment.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 房源列表查询DTO
 * 收敛 RoomController.getRooms / RoomService.getRoomList / RoomMapper.selectRoomPage 的查询入参，
 * 后续新增筛选条件只需在此加字段，不再改动三层方法签名。
 *
 * 写法参考同包 FavoriteQueryDTO（同类查询 DTO：@Data + Serializable + serialVersionUID + 分页字段默认值）
 * 与 LoginDTO（校验注解写法）。
 *
 * 【不要去掉 @Data / 不要手写成无 toString 的普通 POJO】
 * CacheConfig.roomListKeyGenerator 通过 param.toString() 拼接缓存 key，
 * 本对象的 toString 必须包含全部字段（Lombok @Data 自动生成），
 * 否则不同查询条件会生成相同 key，导致房源列表缓存串号。
 */
@Data
public class RoomQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 公寓ID（区域筛选） */
    private Long apartmentId;

    /** 最低租金 */
    private Double minRent;

    /** 最高租金 */
    private Double maxRent;

    /** 户型（如：1室、2室） */
    private String roomType;

    /** 支付方式 */
    private String paymentType;

    /** 关键词搜索 */
    private String keyword;

    /** 排序字段（rent/area），实际生效值由 RoomServiceImpl 的 SortField 枚举白名单回填 */
    private String sortField;

    /** 排序方式（asc/desc），实际生效值由 RoomServiceImpl 的 SortOrder 枚举白名单回填 */
    private String sortOrder;

    /** 页码，默认 1（与原 RoomController @RequestParam(defaultValue = "1") 保持一致） */
    private Integer page = 1;

    /** 每页数量，默认 10（注意不是 FavoriteQueryDTO 的 20，避免静默改变列表默认分页大小） */
    private Integer pageSize = 10;
}
