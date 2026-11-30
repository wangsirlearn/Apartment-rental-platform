package com.pas.apartment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Pas公寓租赁系统 - SpringBoot启动类
 * 项目采用前后端分离架构，后端使用SpringBoot
 *
 */
@SpringBootApplication
@MapperScan("com.pas.apartment.mapper")  // 扫描Mapper接口所在包 自动扫描包下所有 Mapper，无需每个都加注解
@EnableScheduling  // 启用定时任务(用于缓存预热等) @Scheduled()
@EnableCaching     // 启用 Spring Cache 抽象，支持 @Cacheable/@CacheEvict（参考 RoomServiceImpl.getRoomDetail 的手动Redis缓存，升级为声明式）
public class PasApartmentApplication {
    
    /**
     * 应用主入口
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(PasApartmentApplication.class, args);
    }
}
/**
 * 执行流程
 * main()
 *   → SpringApplication.run()
 *     → @SpringBootApplication 生效
 *       → @EnableAutoConfiguration 自动配置
 *       → @ComponentScan 扫描 Bean
 *       → @MapperScan 扫描 Mapper
 *       → @EnableScheduling 启用定时任务
 *     → 启动内嵌 Tomcat
 *     → 应用就绪
 */