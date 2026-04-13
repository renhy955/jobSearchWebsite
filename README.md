# 求职网站 (Job Search Website)

一个功能全面的求职招聘平台，采用前后端分离架构开发。

## 技术栈

### 后端
- **Java 17** - 编程语言
- **Spring Boot 3.2** - 后端框架
- **Spring Security + JWT** - 安全认证
- **Spring Data JPA** - 数据持久化
- **MySQL** - 数据库
- **Maven 3.8.5** - 项目构建

### 前端
- **Vue 3** - 前端框架
- **Vite** - 构建工具
- **Element Plus** - UI组件库
- **Pinia** - 状态管理
- **Vue Router** - 路由管理
- **Axios** - HTTP请求

## 项目结构

```
jobSearchWebsite/
├── backend/                          # 后端项目
│   ├── src/main/java/com/jobsearch/
│   │   ├── config/                  # 配置类
│   │   ├── controller/              # 控制器层
│   │   ├── service/                 # 服务层
│   │   ├── repository/              # 数据访问层
│   │   ├── entity/                  # 实体类
│   │   ├── dto/                     # 数据传输对象
│   │   ├── security/                # 安全配置
│   │   └── exception/               # 异常处理
│   ├── src/main/resources/
│   │   └── application.yml          # 配置文件
│   └── pom.xml                      # Maven配置
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── views/                   # 页面组件
│   │   ├── components/              # 通用组件
│   │   ├── api/                     # API接口
│   │   ├── store/                   # 状态管理
│   │   ├── router/                  # 路由配置
│   │   └── assets/                  # 静态资源
│   ├── package.json
│   └── vite.config.js
└── database/                         # 数据库脚本
    ├── schema.sql                   # 数据库结构
    └── init_data.sql                # 初始数据
```

## 功能特性

### 用户功能
- 用户注册/登录（支持求职者和雇主两种角色）
- 个人资料管理
- 技能标签管理
- 密码修改

### 求职者功能
- 职位搜索与筛选（关键词、地点、类型、薪资等）
- 职位详情查看
- 在线申请职位
- 收藏职位
- 查看申请状态

### 雇主功能
- 公司信息管理
- 发布/编辑/删除职位
- 查看职位申请
- 处理申请（审核、面试、录用、拒绝）

### 管理员功能
- 用户管理
- 职位管理
- 公司认证

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 后端启动

1. 创建数据库
```sql
CREATE DATABASE jobsearch DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置文件 `backend/src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/jobsearch
    username: your_username
    password: your_password
```

3. 启动后端
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080/api` 启动

### 前端启动

1. 安装依赖
```bash
cd frontend
npm install
```

2. 启动开发服务器
```bash
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

## API文档

启动后端后访问 Swagger UI: `http://localhost:8080/api/swagger-ui/index.html`

### 主要API接口

| 接口 | 方法 | 描述 |
|------|------|------|
| /auth/register | POST | 用户注册 |
| /auth/login | POST | 用户登录 |
| /jobs/public/search | POST | 搜索职位 |
| /jobs/public/{id} | GET | 获取职位详情 |
| /applications | POST | 申请职位 |
| /companies/public | GET | 获取公司列表 |

## 数据库设计

### 主要数据表

- **users** - 用户表
- **companies** - 公司表
- **jobs** - 职位表
- **applications** - 申请表
- **skills** - 技能表
- **job_categories** - 职位类别表
- **saved_jobs** - 收藏职位表

## 部署说明

### 后端部署

1. 打包
```bash
cd backend
mvn clean package -DskipTests
```

2. 运行
```bash
java -jar target/job-search-website-1.0.0.jar
```

### 前端部署

1. 构建
```bash
cd frontend
npm run build
```

2. 将 `dist` 目录部署到 Nginx 或其他静态服务器

### Nginx配置示例
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 安全说明

- 使用 JWT 进行身份认证
- 密码使用 BCrypt 加密存储
- 支持 CORS 跨域配置
- 接口权限控制（基于角色）

## 开发指南

### 添加新API

1. 在 `entity` 包创建实体类
2. 在 `repository` 包创建Repository接口
3. 在 `service` 包创建Service类
4. 在 `controller` 包创建Controller类

### 添加新页面

1. 在 `frontend/src/views` 创建Vue组件
2. 在 `frontend/src/router/index.js` 添加路由配置
3. 在 `frontend/src/api/index.js` 添加API调用

## 许可证

MIT License
