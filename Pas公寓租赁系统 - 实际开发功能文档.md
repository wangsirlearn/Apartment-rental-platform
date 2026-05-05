# Pas公寓租赁系统 - 实际开发功能文档

## 文档说明

本文档详细记录了 Pas 公寓租赁系统前后端已开发完成的功能模块、技术实现细节及接口规范。本系统采用前后端分离架构，前端使用 Vue3 + Vite 技术栈，后端使用 Spring Boot + MyBatis Plus 技术栈。

---

## 第一部分：前端功能文档

### 一、项目技术架构

#### 1.1 技术栈详情

| 技术类别 | 技术名称 | 版本 | 用途 |
|---------|---------|------|------|
| 框架 | Vue | 3.3.4 | 核心框架 |
| 构建工具 | Vite | 4.4.9 | 开发服务器与构建 |
| 路由 | Vue Router | 4.2.4 | 单页路由管理 |
| 状态管理 | Pinia | 2.1.6 | 用户状态管理 |
| UI框架 | Element Plus | 2.13.7 | PC端组件库 |
| HTTP客户端 | Axios | 1.5.0 | API请求封装 |
| 样式预处理 | Sass | 1.66.1 | CSS增强 |
| 图标库 | @element-plus/icons-vue | 2.3.2 | UI图标 |

#### 1.2 目录结构

```
apartment-vue/
├── public/                          # 公共静态资源
├── src/
│   ├── api/                         # API接口封装（8个文件）
│   │   ├── index.js                 # Axios实例与拦截器
│   │   ├── room.js                  # 房源API
│   │   ├── user.js                  # 用户API
│   │   ├── appointment.js          # 预约API
│   │   ├── contract.js              # 合同API
│   │   ├── favorite.js              # 收藏API
│   │   └── history.js               # 浏览历史API
│   ├── assets/                      # 静态资源（图片、字体等）
│   ├── components/                  # 公共组件（未详细展开）
│   ├── router/                      # 路由配置
│   │   └── index.js                 # 15个路由+导航守卫
│   ├── store/                       # Pinia状态管理
│   │   └── index.js                 # 用户登录状态管理
│   ├── views/                       # 页面视图（14个页面）
│   │   ├── home/index.vue           # 首页
│   │   ├── room/
│   │   │   ├── list.vue             # 房源列表
│   │   │   └── detail.vue           # 房源详情
│   │   ├── user/
│   │   │   ├── login.vue            # 登录页
│   │   │   ├── profile.vue          # 个人中心
│   │   │   ├── favorites.vue        # 我的收藏
│   │   │   └── history.vue          # 浏览历史
│   │   ├── appointment/
│   │   │   ├── list.vue             # 我的预约
│   │   │   └── create.vue          # 发起预约
│   │   ├── contract/
│   │   │   ├── list.vue             # 我的合同
│   │   │   └── create.vue          # 发起签约
│   │   └── admin/                   # 后台管理页面
│   │       ├── user.vue             # 用户管理
│   │       ├── appointment.vue      # 预约管理
│   │       └── contract.vue         # 合同管理
│   ├── App.vue                      # 根组件（主布局+路由出口）
│   └── main.js                      # 入口文件（Vue挂载+全局注册）
├── index.html                       # HTML模板
├── vite.config.js                   # Vite配置（代理/api->8080）
└── package.json                     # 依赖配置
```

### 二、已开发的功能模块

#### 2.1 用户认证模块

**功能描述：** 提供手机号+密码登录、手机号+验证码登录两种方式

**前端实现：**

| 功能 | 实现文件 | 说明 |
|------|---------|------|
| 登录页面 | `views/user/login.vue` | 美观的登录UI，支持密码/验证码切换 |
| 验证码发送 | `api/user.js` | 调用后端短信发送接口 |
| 登录请求 | `api/user.js` | 登录接口封装 |
| Token存储 | `store/index.js` | localStorage存储 |
| 角色识别 | `views/user/login.vue` | 登录成功后根据role跳转不同页面 |

**登录流程：**

1. 用户输入手机号 + 密码（或手机号 + 验证码）
2. 调用 `/api/auth/login` 接口
3. 后端验证通过返回 token、userId、nickname、role
4. 前端存储 token 到 localStorage
5. 根据 role 跳转：ADMIN -> 后台管理页，USER -> 首页

#### 2.2 首页模块

**功能描述：** 展示品牌公寓、推荐房源、搜索入口

**前端实现：**

| 功能 | 实现文件 | 说明 |
|------|---------|------|
| 轮播区域 | `views/home/index.vue` | 静态背景图（轮播图组件未实现） |
| 搜索表单 | `views/home/index.vue` | 区域/户型/租金筛选 |
| 热门推荐 | `views/home/index.vue` | 调用推荐房源API |
| 品牌公寓 | `views/home/index.vue` | 静态数据（4个公寓） |
| 优势展示 | `views/home/index.vue` | 静态展示4大优势 |
| 跳转房源列表 | `views/home/index.vue` | 搜索参数传递到列表页 |

**数据流程：**

```
首页 -> getRecommendRooms(8) -> /api/rooms/recommend -> 渲染推荐房源卡片
```

#### 2.3 房源模块

**功能描述：** 房源列表展示、详情查看、收藏功能

**前端实现：**

##### 2.3.1 房源列表页（`views/room/list.vue`）

| 功能 | 说明 |
|------|------|
| 筛选条件 | 区域、户型、租金、支付方式 |
| 排序功能 | 默认、价格升序/降序、面积降序 |
| 分页加载 | Element Plus Pagination组件 |
| 状态展示 | 待出租/已出租/已预订 |
| 设施标签 | 显示前4个设施 |
| 图片展示 | detailImages字段，无图时使用占位图 |

**API调用：**

```javascript
getRooms({
  apartmentId,      // 公寓ID（区域筛选）
  roomType,         // 户型
  minRent, maxRent, // 租金范围
  sortField,        // 排序字段
  sortOrder,        // 排序方式
  page,             // 页码
  pageSize          // 每页数量
})
```

##### 2.3.2 房源详情页（`views/room/detail.vue`）

| 功能 | 实现细节 |
|------|----------|
| 图片轮播 | 手动切换，已实现缩略图导航 |
| 房源状态 | 待出租/已出租/已预订 标签展示 |
| 收藏功能 | 点击切换收藏状态，调用API |
| 基本信息 | 位置、房号、面积、朝向卡片展示 |
| 房屋描述 | 文本展示，无数据时显示默认文案 |
| 房屋配套 | 设施标签网格展示 |
| 价格面板 | 月租金、押金、支付方式 |
| 基础信息 | 户型、楼层、装修、电梯 |
| 操作按钮 | 预约看房、立即签约 |
| 浏览记录 | 查看详情自动添加浏览历史 |

**数据流程：**

```
进入详情页 -> getRoomDetail(id) -> /api/rooms/:id
           -> 同时调用 addHistory(id) 记录浏览
           -> 调用 checkFavorite(id) 检查收藏状态
```

##### 2.3.3 收藏功能（`api/favorite.js`）

| 函数 | 接口 | 说明 |
|------|------|------|
| addFavorite | POST /rooms/:id/favorite | 添加收藏 |
| removeFavorite | DELETE /rooms/:id/favorite | 取消收藏 |
| getFavorites | GET /favorites | 获取收藏列表 |
| checkFavorite | GET /favorites/check/:roomId | 检查是否收藏 |

#### 2.4 预约模块

**功能描述：** 发起预约、查看预约、管理预约

**前端实现：**

##### 2.4.1 发起预约页（`views/appointment/create.vue`）

- 从房源详情页传入 roomId
- 选择预约时间（日期选择器）
- 填写联系人、联系电话、备注
- 提交创建预约

##### 2.4.2 我的预约页（`views/appointment/list.vue`）

- 展示用户所有预约记录
- 显示房源信息、预约时间、状态
- 可取消未确认的预约

**API接口（`api/appointment.js`）：**

| 函数 | 接口 | 说明 |
|------|------|------|
| getMyAppointments | GET /appointments | 获取我的预约 |
| createAppointment | POST /appointments | 创建预约 |
| cancelAppointment | DELETE /appointments/:id | 取消预约 |
| getAppointments | GET /admin/appointments | 管理员获取预约 |
| confirmAppointment | PUT /admin/appointments/:id/confirm | 确认预约 |
| completeAppointment | PUT /admin/appointments/:id/complete | 完成预约 |
| rejectAppointment | PUT /admin/appointments/:id/reject | 拒绝预约 |

#### 2.5 合同模块

**功能描述：** 发起签约、查看合同、管理合同

**前端实现：**

##### 2.5.1 发起签约页（`views/contract/create.vue`）

- 从房源详情页传入 roomId
- 填写租期（开始日期、结束日期）
- 选择支付方式
- 确认租金、押金信息
- 提交创建合同

##### 2.5.2 我的合同页（`views/contract/list.vue`）

- 展示用户所有合同
- 显示房源、租期、金额、状态
- 合同状态：待审核/生效中/已到期/已解约

**API接口（`api/contract.js`）：**

| 函数 | 接口 | 说明 |
|------|------|------|
| getMyContracts | GET /contracts | 获取我的合同 |
| createContract | POST /contracts | 创建合同 |
| getContractDetail | GET /contracts/:id | 合同详情 |
| getContracts | GET /admin/contracts | 管理员获取合同 |
| confirmContract | PUT /admin/contracts/:id/confirm | 确认合同 |
| terminateContract | PUT /admin/contracts/:id/terminate | 终止合同 |

#### 2.6 个人中心模块

**功能描述：** 用户信息管理、收藏管理、历史管理

**前端实现：**

##### 2.6.1 个人中心页（`views/user/profile.vue`）

- 展示用户基本信息（头像、昵称、手机号）
- 可编辑修改个人信息
- 调用 `updateUserInfo` 更新用户资料

##### 2.6.2 我的收藏页（`views/user/favorites.vue`）

- 网格展示收藏的房源卡片
- 点击跳转房源详情
- 可取消收藏

##### 2.6.3 浏览历史页（`views/user/history.vue`）

- 列表展示浏览过的房源
- 显示浏览时间
- 可清除历史记录

**API接口（`api/history.js`）：**

| 函数 | 接口 | 说明 |
|------|------|------|
| addHistory | POST /history | 添加浏览记录 |
| getHistoryList | GET /history | 获取浏览历史 |
| clearHistory | DELETE /history | 清除浏览历史 |

#### 2.7 后台管理模块

**功能描述：** 管理员对用户、预约、合同的管理

**前端实现：**

##### 2.7.1 用户管理页（`views/admin/user.vue`）

- 用户列表（分页）
- 查看用户信息
- 启用/禁用用户状态

##### 2.7.2 预约管理页（`views/admin/appointment.vue`）

- 预约列表（分页）
- 确认/完成/拒绝预约操作

##### 2.7.3 合同管理页（`views/admin/contract.vue`）

- 合同列表（分页）
- 确认/终止合同操作

#### 2.8 路由与导航

**路由配置（`router/index.js`）：**

| 路径 | 组件 | 权限 | 说明 |
|------|------|------|------|
| / | redirect /home | 公开 | 根路径重定向 |
| /home | home/index | 公开 | 首页 |
| /login | user/login | 公开 | 登录页 |
| /rooms | room/list | 公开 | 房源列表 |
| /room/:id | room/detail | 公开 | 房源详情 |
| /appointments | appointment/list | 需登录 | 我的预约 |
| /contracts | contract/list | 需登录 | 我的合同 |
| /appointment/create | appointment/create | 需登录 | 发起预约 |
| /contract/create | contract/create | 需登录 | 发起签约 |
| /profile | user/profile | 需登录 | 个人中心 |
| /favorites | user/favorites | 需登录 | 我的收藏 |
| /history | user/history | 需登录 | 浏览历史 |
| /admin/appointments | admin/appointment | 需登录 | 后台预约管理 |
| /admin/users | admin/user | 需登录 | 后台用户管理 |
| /admin/contracts | admin/contract | 需登录 | 后台合同管理 |

**导航守卫（`router/index.js`）：**

```javascript
// 公开页面
const publicPaths = ['/home', '/login', '/rooms', '/room']

// 前置守卫
router.beforeEach((to, from, next) => {
  if (to.path === '/login' || isPublic || userStore.isLoggedIn) {
    next()
  } else {
    next('/login')
  }
})
```

#### 2.9 状态管理

**Pinia Store（`store/index.js`）：**

```javascript
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null
  }),
  getters: {
    isLoggedIn: state => !!state.token
  },
  actions: {
    setToken(token) { ... },
    async fetchUserInfo() { ... },
    logout() { ... }
  }
})
```

#### 2.10 HTTP请求封装

**Axios实例（`api/index.js`）：**

```javascript
const request = axios.create({
  baseURL: '/api',        // 基础URL
  timeout: 10000          // 10秒超时
})

// 请求拦截器：注入Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一错误处理
request.interceptors.response.use(
  response => {
    if (res.code === 200 || res.code === 201) return res
    else if (res.code === 401) { /* 跳转登录 */ }
    else { /* Toast错误提示 */ }
  },
  error => { /* 网络错误提示 */ }
)
```

---

## 第二部分：后端功能文档

### 一、项目技术架构

#### 1.1 技术栈详情

| 技术类别 | 技术名称 | 版本 | 用途 |
|---------|---------|------|------|
| 框架 | Spring Boot | 2.7.18 | Web服务框架 |
| ORM | MyBatis Plus | 3.5.3.1 | 数据持久化 |
| 数据库 | MySQL | 8.0.33 | 关系型数据库 |
| 缓存 | Redis | - | 数据缓存（Spring Data Redis） |
| 认证 | JWT | 0.11.5 | Token认证 |
| JSON | FastJSON | 1.2.83 | JSON处理 |
| 校验 | Spring Validation | - | 参数校验 |
| 构建 | Maven | - | 项目构建 |

#### 1.2 目录结构

```
apartment-java/
├── src/main/java/com/pas/apartment/
│   ├── common/                      # 公共组件（7个类）
│   │   ├── R.java                   # 统一响应封装
│   │   ├── PageResult.java          # 分页结果封装
│   │   ├── BusinessException.java   # 业务异常
│   │   ├── ForbiddenException.java # 禁止访问异常
│   │   ├── NotFoundException.java   # 资源不存在异常
│   │   ├── UnauthorizedException.java # 未授权异常
│   │   └── GlobalExceptionHandler.java # 全局异常处理
│   ├── config/                      # 配置类（3个）
│   │   ├── MyBatisPlusConfig.java  # MyBatis Plus配置
│   │   ├── RedisConfig.java         # Redis配置
│   │   └── WebMvcConfig.java        # Web MVC配置（拦截器注册）
│   ├── constant/                    # 常量定义（2个）
│   │   ├── BusinessCode.java        # 业务状态码
│   │   └── Role.java                # 角色常量
│   ├── controller/                   # 控制器层
│   │   ├── auth/                    # 认证模块
│   │   │   ├── AuthController.java # 登录接口
│   │   │   └── SmsController.java  # 短信接口（未完整实现）
│   │   ├── user/                    # 用户模块
│   │   │   └── UserController.java  # 用户CRUD
│   │   ├── room/                    # 房源模块
│   │   │   └── RoomController.java  # 房源CRUD+收藏+推荐
│   │   ├── appointment/             # 预约模块
│   │   │   └── AppointmentController.java # 预约CRUD
│   │   ├── contract/                 # 合同模块
│   │   │   └── ContractController.java    # 合同CRUD
│   │   ├── favorite/                 # 收藏模块
│   │   │   └── FavoriteController.java    # 收藏管理
│   │   ├── history/                  # 浏览历史模块
│   │   │   └── BrowseHistoryController.java # 浏览记录
│   │   └── admin/                    # 后台管理模块
│   │       ├── UserAdminController.java    # 用户管理
│   │       ├── AppointmentAdminController.java # 预约管理
│   │       ├── ContractAdminController.java    # 合同管理
│   │       ├── RoomAdminController.java       # 房源管理
│   │       └── ApartmentAdminController.java  # 公寓管理
│   ├── dto/                          # 数据传输对象（6个）
│   ├── entity/                       # 实体类（12个）
│   ├── mapper/                       # 数据访问层（10个）
│   ├── service/                      # 业务接口（8个）+ 实现（8个）
│   ├── utils/                        # 工具类
│   │   └── JwtUtil.java              # JWT工具
│   └── vo/                           # 视图对象（5个）
├── src/main/resources/
│   ├── application.yml               # 应用配置
│   ├── mapper/                       # MyBatis XML
│   │   ├── RoomMapper.xml            # 房源复杂查询
│   │   └── SmsCodeMapper.xml         # 短信查询
│   ├── schema.sql                    # 建表脚本
│   └── test_data.sql                 # 测试数据
└── pom.xml                           # Maven依赖
```

### 二、已开发功能模块

#### 2.1 认证模块

**功能描述：** 手机号+密码登录、手机号+验证码登录、JWT Token认证

**后端实现：**

##### 2.1.1 登录接口（`AuthController.java`）

```java
@PostMapping("/login")
public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
    // 支持两种登录方式：
    // 1. 手机号+密码登录
    // 2. 手机号+验证码登录
    LoginVO loginVO = userService.login(loginDTO);
    return R.ok(loginVO);
}
```

##### 2.1.2 登录服务（`UserServiceImpl.java`）

| 功能 | 说明 |
|------|------|
| 密码登录 | 验证手机号+密码，支持MD5/Bcrypt两种加密方式 |
| 验证码登录 | 验证手机号+验证码，验证码错误自动创建新用户 |
| Token生成 | JWT生成，包含userId和role |
| 用户状态检查 | 禁用账号不允许登录 |
| 登录时间更新 | 记录最后登录时间 |

**验证码处理（`SmsCodeServiceImpl.java`）：**

- 验证码存储到Redis，5分钟有效期
- 验证码类型：LOGIN
- 验证通过后标记为已使用
- ⚠️ 注意：短信发送功能未对接真实短信服务商

##### 2.1.3 JWT工具（`JwtUtil.java`）

```java
// 生成Token
public String generateToken(Long userId, String role)
// 解析Token
public Claims parseToken(String token)
// 验证Token
public boolean validateToken(String token)
```

**配置信息（application.yml）：**

```yaml
jwt:
  secret: cGFzX2FwYXJtdF9qd3Rfc2VjcmV0X2tleV8yMDIz
  expire-time: 604800000  # 7天
```

##### 2.1.4 拦截器（`interceptor/JwtInterceptor.java`）

- 验证请求头中的JWT Token
- 解析Token获取userId和role
- 存入request属性供后续使用
- 公开接口（/auth/*, /rooms等）跳过验证

**配置注册（WebMvcConfig.java）：**

```java
registry.addInterceptor(jwtInterceptor)
    .addPathPatterns("/**")
    .excludePathPatterns("/auth/**", "/rooms", "/rooms/**");
```

#### 2.2 用户模块

**功能描述：** 用户信息获取、用户信息更新、用户状态管理

**后端实现：**

##### 2.2.1 用户控制器（`UserController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取当前用户信息 | GET | /user/info | 返回用户详细信息 |
| 更新用户信息 | PUT | /user/info | 更新用户资料 |

##### 2.2.2 用户服务（`UserServiceImpl.java`）

| 方法 | 说明 |
|------|------|
| getUserById | 根据ID获取用户信息 |
| updateUser | 更新用户信息（昵称、性别等） |
| getAdminList | 后台分页获取用户列表 |
| updateStatus | 后台启用/禁用用户 |

#### 2.3 房源模块

**功能描述：** 房源列表查询、详情查看、推荐房源、收藏管理、浏览历史

**后端实现：**

##### 2.3.1 房源控制器（`RoomController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 房源列表 | GET | /rooms | 分页+筛选+排序 |
| 房源详情 | GET | /rooms/{id} | 含浏览历史记录 |
| 推荐房源 | GET | /rooms/recommend | 首页推荐 |
| 添加收藏 | POST | /rooms/{id}/favorite | 添加收藏 |
| 取消收藏 | DELETE | /rooms/{id}/favorite | 取消收藏 |

##### 2.3.2 房源服务（`RoomServiceImpl.java`）

**核心功能：**

| 方法 | 说明 |
|------|------|
| getRoomList | 分页查询房源，支持apartmentId、minRent、maxRent、roomType、keyword筛选，支持rent/area排序 |
| getRoomDetail | 查询房源详情，含公寓信息、设施信息，Redis缓存30分钟 |
| getRecommendRooms | 获取待出租房源作为推荐 |
| addBrowseHistory | 添加浏览记录（自动调用） |
| addFavorite | 添加收藏（防重复） |
| removeFavorite | 取消收藏 |
| getFavoriteIds | 获取用户收藏的房源ID列表 |

**Redis缓存（RoomServiceImpl.java）：**

```java
// 缓存key前缀
private static final String ROOM_CACHE_PREFIX = "room:";
// 缓存过期时间：30分钟
private static final long ROOM_CACHE_TTL = 30 * 60;
```

##### 2.3.3 复杂查询（RoomMapper.xml）

```xml
<!-- 房源分页查询 -->
<select id="selectRoomPage">
  <!-- 多表关联：t_room + t_apartment -->
  <!-- 支持筛选条件 -->
  <!-- 支持排序 -->
</select>

<!-- 房源详情查询 -->
<select id="selectRoomDetail">
  <!-- 关联公寓信息 -->
  <!-- 关联设施信息 -->
</select>
```

#### 2.4 预约模块

**功能描述：** 发起预约、查看预约、取消预约、管理员处理

**后端实现：**

##### 2.4.1 预约控制器（`AppointmentController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 我的预约 | GET | /appointments | 获取用户预约列表 |
| 创建预约 | POST | /appointments | 创建新预约 |
| 取消预约 | DELETE | /appointments/{id} | 取消预约 |

##### 2.4.2 预约服务（`AppointmentServiceImpl.java`）

| 方法 | 说明 |
|------|------|
| getUserAppointments | 获取用户的所有预约 |
| create | 创建预约（自动关联用户和房源） |
| cancel | 取消预约（仅可取消待确认的预约） |
| getAdminList | 管理员获取所有预约 |
| confirm | 管理员确认预约 |
| complete | 管理员标记完成 |
| reject | 管理员拒绝 |

#### 2.5 合同模块

**功能描述：** 发起签约、查看合同、合同详情

**后端实现：**

##### 2.5.1 合同控制器（`ContractController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 我的合同 | GET | /contracts | 获取用户合同列表 |
| 创建合同 | POST | /contracts | 创建新合同 |
| 合同详情 | GET | /contracts/{id} | 获取合同详情 |

##### 2.5.2 合同服务（`ContractServiceImpl.java`）

| 方法 | 说明 |
|------|------|
| getUserContracts | 获取用户的所有合同 |
| create | 创建合同（自动生成合同编号） |
| getById | 根据ID获取合同详情 |
| getAdminList | 管理员获取所有合同 |
| confirm | 管理员确认合同生效 |
| terminate | 管理员终止合同 |

#### 2.6 收藏模块

**功能描述：** 添加收藏、取消收藏、收藏列表、检查收藏状态

**后端实现：**

##### 2.6.1 收藏控制器（`FavoriteController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 添加收藏 | POST | /favorite | 添加收藏 |
| 取消收藏 | DELETE | /favorite/{roomId} | 取消收藏 |
| 收藏列表 | GET | /favorite | 获取收藏列表 |
| 检查收藏 | GET | /favorite/check/{roomId} | 检查是否已收藏 |

#### 2.7 浏览历史模块

**功能描述：** 记录浏览历史、查询历史、清除历史

**后端实现：**

##### 2.7.1 浏览历史控制器（`BrowseHistoryController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 添加记录 | POST | /history | 添加浏览记录 |
| 历史列表 | GET | /history | 获取浏览历史 |
| 清除历史 | DELETE | /history | 清除所有历史 |

#### 2.8 后台管理模块

**功能描述：** 管理员对用户、预约、合同、房源、公寓的管理

##### 2.8.1 用户管理（`UserAdminController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户列表 | GET | /admin/users | 分页获取用户 |
| 更新状态 | PUT | /admin/users/{id}/status | 启用/禁用用户 |

##### 2.8.2 预约管理（`AppointmentAdminController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 预约列表 | GET | /admin/appointments | 分页获取预约 |
| 确认预约 | PUT | /admin/appointments/{id}/confirm | 确认 |
| 完成预约 | PUT | /admin/appointments/{id}/complete | 完成 |
| 拒绝预约 | PUT | /admin/appointments/{id}/reject | 拒绝 |

##### 2.8.3 合同管理（`ContractAdminController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 合同列表 | GET | /admin/contracts | 分页获取合同 |
| 确认合同 | PUT | /admin/contracts/{id}/confirm | 确认生效 |
| 终止合同 | PUT | /admin/contracts/{id}/terminate | 终止 |

##### 2.8.4 房源管理（`RoomAdminController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 房源列表 | GET | /admin/rooms | 分页获取房源 |

##### 2.8.5 公寓管理（`ApartmentAdminController.java`）

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 公寓列表 | GET | /admin/apartments | 分页获取公寓 |
| 创建公寓 | POST | /admin/apartments | 创建公寓 |
| 更新公寓 | PUT | /admin/apartments/{id} | 更新公寓 |
| 删除公寓 | DELETE | /admin/apartments/{id} | 删除公寓 |

#### 2.9 统一响应格式

**成功响应（R.java）：**

```json
{
  "code": 200,
  "message": "success",
  "data": {...},
  "timestamp": 1699999999999
}
```

**分页响应（PageResult.java）：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [...],
    "total": 100,
    "current": 1,
    "size": 10
  }
}
```

**异常处理（GlobalExceptionHandler.java）：**

- 业务异常：返回对应错误码和消息
- 参数校验异常：返回400和校验错误信息
- 未授权异常：返回401
- 禁止访问异常：返回403
- 资源不存在异常：返回404

#### 2.10 数据库表结构

**核心表（11张）：**

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| t_user | 用户表 | phone, password, nickname, role, status |
| t_apartment | 公寓表 | name, address, area_id, status |
| t_room | 房源表 | apartment_id, room_number, rent, room_status |
| t_facility | 设施表 | name, icon, category |
| t_room_facility | 房源设施关联 | room_id, facility_id |
| t_appointment | 预约表 | user_id, room_id, appointment_time, status |
| t_contract | 合同表 | user_id, room_id, start_date, end_date, status |
| t_favorite | 收藏表 | user_id, room_id（唯一索引） |
| t_browse_history | 浏览历史 | user_id, room_id, create_time |
| t_area | 区域表 | name, parent_id, level |
| t_sms_code | 短信验证码 | phone, code, expire_time, status |

---

## 第三部分：接口API汇总

### 前端调用接口

| 模块 | 接口路径 | 方法 | 说明 |
|------|---------|------|------|
| 认证 | /api/auth/login | POST | 登录 |
| 认证 | /api/auth/logout | GET | 退出登录 |
| 用户 | /api/sms/send | POST | 发送验证码 |
| 用户 | /api/users/info | GET | 获取用户信息 |
| 用户 | /api/users/info | PUT | 更新用户信息 |
| 用户 | /api/admin/users | GET | 用户列表（管理） |
| 用户 | /api/admin/users/{id}/status | PUT | 更新用户状态 |
| 房源 | /api/rooms | GET | 房源列表 |
| 房源 | /api/rooms/{id} | GET | 房源详情 |
| 房源 | /api/rooms/recommend | GET | 推荐房源 |
| 房源 | /api/rooms/{id}/favorite | POST | 添加收藏 |
| 房源 | /api/rooms/{id}/favorite | DELETE | 取消收藏 |
| 预约 | /api/appointments | GET | 我的预约 |
| 预约 | /api/appointments | POST | 创建预约 |
| 预约 | /api/appointments/{id} | DELETE | 取消预约 |
| 预约 | /api/admin/appointments | GET | 预约列表（管理） |
| 预约 | /api/admin/appointments/{id}/confirm | PUT | 确认预约 |
| 预约 | /api/admin/appointments/{id}/complete | PUT | 完成预约 |
| 预约 | /api/admin/appointments/{id}/reject | PUT | 拒绝预约 |
| 合同 | /api/contracts | GET | 我的合同 |
| 合同 | /api/contracts | POST | 创建合同 |
| 合同 | /api/contracts/{id} | GET | 合同详情 |
| 合同 | /api/admin/contracts | GET | 合同列表（管理） |
| 合同 | /api/admin/contracts/{id}/confirm | PUT | 确认合同 |
| 合同 | /api/admin/contracts/{id}/terminate | PUT | 终止合同 |
| 收藏 | /api/favorite | GET | 收藏列表 |
| 收藏 | /api/favorite | POST | 添加收藏 |
| 收藏 | /api/favorite/{roomId} | DELETE | 取消收藏 |
| 收藏 | /api/favorite/check/{roomId} | GET | 检查收藏 |
| 历史 | /api/history | POST | 添加历史 |
| 历史 | /api/history | GET | 历史列表 |
| 历史 | /api/history | DELETE | 清除历史 |
| 公寓 | /api/admin/apartments | GET | 公寓列表（管理） |
| 公寓 | /api/admin/apartments | POST | 创建公寓 |
| 公寓 | /api/admin/apartments/{id} | PUT | 更新公寓 |
| 公寓 | /api/admin/apartments/{id} | DELETE | 删除公寓 |

---

## 第四部分：开发环境配置

### 前端配置

```bash
# 安装依赖
npm install

# 启动开发服务器（端口3000）
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

### 后端配置

```yaml
# application.yml 关键配置
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pas_apartment
    username: root
    password: 306218
  redis:
    host: localhost
    port: 6379

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml

jwt:
  secret: cGFzX2FwYXJ0bWVudF9qd3Rfc2VjcmV0X2tleV8yMDIz
  expire-time: 604800000
```

### 启动顺序

1. 启动MySQL服务，创建数据库（执行schema.sql）
2. 启动Redis服务
3. 启动后端：mvn spring-boot:run（端口8080）
4. 启动前端：npm run dev（端口3000）

---

## 附录：代码位置索引

### 前端关键文件

| 功能 | 文件路径 |
|------|----------|
| 入口 | `src/main.js` |
| 根组件 | `src/App.vue` |
| 路由 | `src/router/index.js` |
| 状态 | `src/store/index.js` |
| 请求封装 | `src/api/index.js` |
| 登录页 | `src/views/user/login.vue` |
| 首页 | `src/views/home/index.vue` |
| 房源列表 | `src/views/room/list.vue` |
| 房源详情 | `src/views/room/detail.vue` |
| 预约页 | `src/views/appointment/list.vue` |
| 合同页 | `src/views/contract/list.vue` |

### 后端关键文件

| 功能 | 文件路径 |
|------|----------|
| 启动类 | `PasApartmentApplication.java` |
| 配置 | `src/main/resources/application.yml` |
| 认证控制器 | `controller/auth/AuthController.java` |
| 用户控制器 | `controller/user/UserController.java` |
| 房源控制器 | `controller/room/RoomController.java` |
| 预约控制器 | `controller/appointment/AppointmentController.java` |
| 合同控制器 | `controller/contract/ContractController.java` |
| 用户服务 | `service/impl/UserServiceImpl.java` |
| 房源服务 | `service/impl/RoomServiceImpl.java` |
| JWT工具 | `utils/JwtUtil.java` |
| 统一响应 | `common/R.java` |
| 建表脚本 | `resources/schema.sql` |

---


**项目名称：** Pas公寓租赁系统  
**项目技术：** Vue3 + Spring Boot