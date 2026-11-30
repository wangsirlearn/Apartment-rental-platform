package com.pas.apartment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("t_apartment")
/**
 * 映射到数据库的表名 t_apartment
 */

/**
 * Serializable 是 Java 提供的一个空的标记接口（里面没有任何方法）；
 * 作用：告诉 JVM：这个类的对象可以被「序列化」；
 * Apartment 实现它，是为了让这个公寓对象可以被缓存、网络传输、集群共享
 * 在该项目中可用可不用，已经配置了 RedisConfig，实现了序列化，保留是因为
 * 1，HttpSession 存对象 → 建议 implements Serializable
 * 2，Spring Session 分布式 Session → 必须实现 Serializable
 *
 * 通俗比喻
 * 内存中的 Java 对象 = 一座房子（只能在当前内存里待着，没法移动、传输）
 * 序列化 = 把房子拆成一堆建材（二进制字节流）
 * 反序列化 = 把建材重新拼成房子
 * 专业定义
 * 序列化：将内存中的 Java 对象 → 转换成 二进制字节流
 * 反序列化：将 二进制字节流 → 还原成 内存中的 Java 对象
 */
/**
 * 1. 缓存存储需要序列化
 * 该项目使用了 Redis 缓存（RoomServiceImpl.java 中缓存房源详情 30 分钟）。Redis 作为外部存储，对象必须序列化为字节流才能传输和存储。
 * 2. MyBatis Plus 二级缓存要求
 * MyBatis Plus 的二级缓存（如果需要开启）要求所有缓存的对象实现 Serializable。即使当前项目没开，遵循规范是个好习惯。
 * 3. Session / 分布式部署
 * 如果将来把实体对象存入 HttpSession（比如存登录用户信息），或进行分布式部署需要跨 JVM 传输对象，都必须实现 Serializable。
 * 4. 统一响应类 R 也实现了
 * 注意 common/R.java 也实现了 Serializable（R.java:22），因为它在 Controller 返回值中需要被 Jackson 序列化为 JSON，虽然 JSON 序列化不强制要求 Serializable，但 Spring Boot 底层在某些场景（如 Redis 缓存、分布式会话）仍会用到 Java 原生序列化。
 * 唯一不需要的情况
 * 如果确认该实体永远不会被 Redis 缓存、不会存 Session、不会跨 JVM 传输、也不会开启 MyBatis 二级缓存，那么可以不加。但对于企业级项目，加上 Serializable 是一个安全的防御性编程习惯。
 */
public class Apartment implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 这是序列化版本号，是序列化的「身份证」。
     * 作用：保证兼容性
     * 序列化时，会把这个版本号一起写进二进制流；
     * 反序列化时，JVM 会对比流里的版本号和类里的版本号；
     * 一致 → 正常还原；不一致 → 直接报错。
     * 为什么要手动写死 1L？
     * 如果不写，Java 会自动根据类的结构生成一个版本号；
     * 一旦你修改了实体类（加字段、改字段），自动生成的版本号就会变；
     * 之前序列化存到 Redis 的数据，反序列化会直接失败！
     * 手动写死 1L，就算改了类，也能兼容旧数据，不会报错
     */

    @TableId(value = "id", type = IdType.AUTO)
    //后端注解	负责告诉MyBatisPlus：插入后要把这个id取回来，填回Java对象的属性里
    /**
     * 插入后无法直接获取生成的id，需要额外查询：
     * // 不回填的情况
     * apartmentMapper.insert(apt);  // 插入成功，但 apt.getId() = null
     * // 必须再查一次才能知道id
     * Long generatedId = apartmentMapper.selectOne(...).getId();
     * 所以这个注解是为了开发便利，让insert后直接能用对象的id。
     */
    private Long id; // 公寓ID，对应数据库 apartments 表的主键

    private String name;

    private String address;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private Long areaId;

    private Integer buildingCount;

    private Integer floorCount;

    private Integer buildYear;

    private Integer hasElevator;

    private Integer hasParking;

    private BigDecimal parkingFee;

    private BigDecimal propertyFee;

    private String description;

    private String coverImage;

    private Integer status;

    private Date createTime;

    private Date updateTime;

    @TableLogic
    // 逻辑删除标记 实际上是未删除，只是标记为已删除，可以恢复，保护重要数据
    private Integer isDeleted;
}