package com.pas.apartment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pas.apartment.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;



@Mapper
public interface BrowseHistoryMapper extends BaseMapper<BrowseHistory> {

    /**
     * ── 分页方式统一 ──
     * 【旧代码】使用手动 LIMIT #{offset}, #{limit} 实现分页，
     * 需要自行计算 offset、手动写 count 查询，且深度分页时 OFFSET 过大会有性能问题。
     * 【修复】新增基于 MyBatis Plus Page 参数的查询方法，复用 PaginationInnerInterceptor
     * 自动完成 count + LIMIT，与项目中其他模块的分页写法保持一致。
     *
     * 旧方法保留以兼容其他调用方（若有），新代码请使用 MyBatis Plus Page 方式。
     */
    // @Select("SELECT room_id FROM t_browse_history WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    // List<Long> selectUserBrowseRoomIds(Long userId, int offset, int limit);

    /**
     * 使用 MyBatis Plus 分页插件查询用户浏览记录
     * 自动处理 count + LIMIT，避免手动计算 offset
     */
    @Select("SELECT room_id FROM t_browse_history WHERE user_id = #{userId} ORDER BY create_time DESC")
    IPage<Long> selectUserBrowseRoomIdsPage(Page<?> page, @Param("userId") Long userId);
}