package com.pas.apartment.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyBatisPlusConfig {
    /**
     * 用于启用分页功能
     * @return
     */
    @Bean  // 创建 MybatisPlusInterceptor Bean，注入 Spring 容器
    public MybatisPlusInterceptor mybatisPlusInterceptor() {

        // 1. 创建 MyBatisPlus 拦截器
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 2. 添加内部拦截器：分页拦截器
        interceptor.addInnerInterceptor(
                new PaginationInnerInterceptor(DbType.MYSQL)  // 指定 MySQL 数据库
        );

        // 3. 返回拦截器实例
        return interceptor;
    }
    /**
     * MybatisPlusInterceptor	MyBatisPlus 核心拦截器，可添加多个功能插件
     * PaginationInnerInterceptor	分页插件，负责拦截SQL并自动改写为分页查询
     * DbType.MYSQL	指定数据库类型为 MySQL
     *
     * 方法名	自动分页	特点
     * selectPage	✅	参数带 Page
     * selectMapsPage	✅	参数带 Page
     * selectCount	✅	统计总数
     */
}