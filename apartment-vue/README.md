# Pas公寓租赁系统 - Vue3前端

## 项目介绍
移动端公寓租赁平台，使用Vue3 + Element-Plus组件库开发。

## 运行项目

### 1. 安装依赖
```bash
cd apartment-vue
npm install
```

### 2. 运行开发服务器
```bash
npm run dev
```
访问 http://localhost:3000

### 3. 打包项目
```bash
npm run build
```

## 前后端联调



### 联调配置
项目已配置好代理，vite.config.js中已将/api请求代理到后端 http://localhost:8080

### 启动顺序
1. MySQL: 端口3306
2. Redis: 端口6379
3. 后端: java -jar target/apartment-1.0.0.jar (端口8080)
4. 前端: npm run dev (端口3000)

## 功能模块
- 首页： banner、导航、推荐房源
- 登录： 手机号+短信验证码
- 房源列表： 分页加载、筛选
- 房源详情： 查看、预约
- 预约管理： 查看、取消预约
- 合同管理： 查看合同