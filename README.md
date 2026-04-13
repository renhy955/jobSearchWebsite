# 求职招聘网站

一个功能全面的求职招聘平台，采用前后端分离架构，支持求职者、雇主和管理员三种角色。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.x
- Spring Security + JWT
- Spring Data JPA
- MySQL 8.0
- Maven 3.8.5

### 前端
- Vue 3
- Element Plus UI
- Pinia 状态管理
- Vue Router 4
- Axios
- Vite

## 功能特性

### 求职者功能
- 用户注册/登录
- 浏览和搜索职位
- 高级筛选（地点、行业、职位类型、薪资等）
- 查看职位详情
- 查看企业信息
- 在线投递简历
- 管理个人资料
- 查看申请记录

### 雇主功能
- 企业信息管理
- 发布/编辑/删除职位
- 查看收到的求职申请
- 处理申请（审核、面试邀请、录用等）
- 企业认证

### 管理员功能
- 用户管理
- 职位管理
- 企业审核
- 申请记录查看
- 系统设置
- 数据统计

## 项目结构

```
jobSearchWebsite/
├── jobsearch-backend/          # 后端项目
│   ├── src/main/java/com/jobsearch/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── dto/              # 数据传输对象
│   │   ├── entity/           # 实体类
│   │   ├── repository/       # 数据访问层
│   │   ├── security/         # 安全配置
│   │   └── service/          # 业务逻辑层
│   └── src/main/resources/
│       └── application.yml   # 应用配置
│
└── jobsearch-frontend/        # 前端项目
    ├── src/
    │   ├── api/              # API接口
    │   ├── components/       # 公共组件
    │   ├── router/           # 路由配置
    │   ├── stores/           # 状态管理
    │   └── views/            # 页面视图
    └── package.json
```

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Node.js 18+
- Maven 3.8.5+

### 后端启动

1. 创建数据库
```sql
CREATE DATABASE jobsearch CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置
编辑 `jobsearch-backend/src/main/resources/application.yml`，配置数据库连接信息。

3. 运行项目
```bash
cd jobsearch-backend
mvn spring-boot:run
```

后端服务默认运行在 http://localhost:8080

### 前端启动

```bash
cd jobsearch-frontend
npm install
npm run dev
```

前端开发服务器默认运行在 http://localhost:5173

## 默认账号

系统初始化时会创建以下默认账号：

- 管理员：admin / admin123
- 求职者：jobseeker / password
- 雇主：employer / password

## API文档

主要API接口：

### 认证
- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录

### 职位
- GET /api/jobs - 职位列表
- GET /api/jobs/{id} - 职位详情
- POST /api/jobs - 创建职位（雇主）
- PUT /api/jobs/{id} - 更新职位
- DELETE /api/jobs/{id} - 删除职位

### 申请
- POST /api/applications - 提交申请
- GET /api/applications/my - 我的申请
- GET /api/applications/received - 收到的申请（雇主）
- PUT /api/applications/{id}/status - 更新申请状态

### 企业
- GET /api/companies - 企业列表
- GET /api/companies/{id} - 企业详情
- GET /api/companies/profile - 企业资料
- PUT /api/companies/profile - 更新企业资料

### 管理员
- GET /api/admin/stats - 统计数据
- GET /api/admin/users - 用户列表
- GET /api/admin/jobs - 所有职位
- GET /api/admin/companies - 企业列表

## 开发计划

- [x] 基础架构搭建
- [x] 用户认证系统
- [x] 职位管理
- [x] 申请管理
- [x] 企业信息
- [x] 管理后台
- [ ] 消息通知
- [ ] 文件上传优化
- [ ] 搜索优化（Elasticsearch）
- [ ] 缓存优化（Redis）

## 许可证

MIT License
