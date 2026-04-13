# JobSearch - 求职招聘网站

一个功能全面的现代化求职招聘平台，使用 **Java 17 + Spring Boot 3 + Vue 3** 技术栈构建。

## 🌟 功能特性

### 🎯 核心功能
- **职位搜索与浏览** - 支持关键词、地点、行业、工作类型多维度筛选
- **用户系统** - 支持求职者/雇主/管理员三种角色，JWT认证
- **职位申请** - 在线提交申请，上传简历
- **个人资料管理** - 完善的求职者资料和雇主公司信息
- **管理后台** - 完整的用户和内容管理功能

### 👤 用户角色
1. **求职者 (JOB_SEEKER)**
   - 浏览/搜索职位
   - 提交职位申请
   - 管理个人资料和简历
   - 查看申请状态

2. **雇主 (EMPLOYER)**
   - 发布/管理职位
   - 查看和处理收到的申请
   - 更新申请状态（待处理/审核中/已入选/已拒绝/已录用）

3. **管理员 (ADMIN)**
   - 系统数据概览仪表盘
   - 用户管理（启用/禁用/删除用户）
   - 系统配置管理

## 🏗️ 技术架构

### 后端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.4 | 应用框架 |
| Spring Security | 6.x | 安全认证 |
| Spring Data JPA | 3.x | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| JWT | 0.11.5 | Token认证 |
| Maven | 3.8.5 | 构建工具 |

### 前端技术栈
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| Vue Router | 4.3.x | 路由管理 |
| Pinia | 2.1.x | 状态管理 |
| Element Plus | 2.6.x | UI组件库 |
| Axios | 1.6.x | HTTP客户端 |
| Vite | 5.2.x | 构建工具 |
| Sass | 1.75.x | CSS预处理器 |

## 📁 项目结构
```
jobSearchWebsite/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/jobsearch/
│   │   ├── entity/                   # 数据实体
│   │   │   ├── User.java
│   │   │   ├── Job.java
│   │   │   ├── Application.java
│   │   │   ├── Company.java
│   │   │   ├── JobSeekerProfile.java
│   │   │   ├── WorkExperience.java
│   │   │   ├── Education.java
│   │   │   └── SavedJob.java
│   │   ├── repository/               # Repository层
│   │   ├── service/                  # Service层
│   │   ├── controller/               # Controller层
│   │   ├── security/                 # JWT安全认证
│   │   ├── config/                   # 配置类
│   │   ├── dto/                      # DTO传输对象
│   │   ├── exception/                # 全局异常处理
│   │   └── JobSearchApplication.java # 启动类
│   ├── src/main/resources/
│   │   └── application.yml           # 应用配置
│   └── pom.xml
│
├── frontend/                         # Vue 3 前端
│   ├── src/
│   │   ├── views/                    # 页面组件
│   │   │   ├── Home.vue              # 首页
│   │   │   ├── Jobs.vue              # 职位列表
│   │   │   ├── JobDetail.vue         # 职位详情
│   │   │   ├── Login.vue             # 登录
│   │   │   ├── Register.vue          # 注册
│   │   │   ├── Profile.vue           # 个人资料
│   │   │   ├── MyApplications.vue    # 我的申请
│   │   │   ├── employer/             # 雇主端页面
│   │   │   └── admin/                # 管理后台
│   │   ├── components/               # 公共组件
│   │   ├── api/                      # API接口
│   │   ├── stores/                   # Pinia状态
│   │   ├── router/                   # 路由配置
│   │   └── assets/styles/            # 全局样式
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
└── database/
    └── init.sql                      # 数据库初始化脚本
```

## 🚀 快速开始

### 前置要求
- JDK 17+
- Maven 3.8.5+
- Node.js 18+
- MySQL 8.0+

### 1. 数据库初始化
```bash
# 登录MySQL
mysql -u root -p

# 执行初始化脚本
source database/init.sql
```

> 默认管理员账号: `admin@jobsearch.com` / `admin123`

### 2. 启动后端服务
```bash
cd backend

# 修改数据库配置
# 编辑 src/main/resources/application.yml 中的数据库连接信息

# 启动
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 3. 启动前端服务
```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

## 🔌 API 接口文档

启动后端服务后访问: `http://localhost:8080/swagger-ui.html`

### 核心API端点
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | 公开 |
| POST | `/api/auth/login` | 用户登录 | 公开 |
| GET | `/api/jobs` | 获取职位列表 | 公开 |
| GET | `/api/jobs/search` | 搜索职位 | 公开 |
| GET | `/api/jobs/{id}` | 获取职位详情 | 公开 |
| POST | `/api/jobs` | 发布职位 | 雇主/管理员 |
| POST | `/api/applications` | 提交申请 | 求职者 |
| GET | `/api/applications/user/{userId}` | 用户申请列表 | 求职者 |
| GET | `/api/applications/job/{jobId}` | 职位申请列表 | 雇主/管理员 |

## 🔐 安全特性

1. **密码加密** - BCrypt强哈希加密
2. **JWT认证** - 无状态Token认证机制
3. **角色权限** - 基于角色的接口访问控制
4. **CORS配置** - 安全的跨域配置
5. **输入验证** - 服务端数据校验
6. **SQL防注入** - JPA预编译查询

## 🎨 设计特色

### 响应式设计
- 完美适配桌面端、平板、手机
- 移动端优先的设计理念
- 流畅的交互动画

### UI特色
- 现代化简洁界面风格
- Element Plus组件库
- 统一的设计语言
- 清晰的信息层级

## 📊 数据库设计

核心数据表：
- **users** - 用户表（含角色区分）
- **companies** - 公司表
- **jobs** - 职位表
- **applications** - 申请表
- **job_seeker_profiles** - 求职者资料表
- **work_experiences** - 工作经历表
- **educations** - 教育背景表
- **saved_jobs** - 收藏职位表

## 🧪 测试说明

项目包含完整的Mock数据，在后端服务未启动或接口异常时，前端会自动使用Mock数据展示页面效果，便于开发和测试。

## 📈 性能优化

1. **后端**
   - 数据库索引优化
   - 分页查询支持
   - JPA二级缓存
   - 连接池配置

2. **前端**
   - Vue 3 Composition API
   - 路由懒加载
   - 组件按需引入
   - Vite构建优化

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支
3. 提交更改
4. 创建 Pull Request

## 📄 开源协议

MIT License
