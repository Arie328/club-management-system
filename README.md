# 湘潭大学社团活动一站式管理系统

## 项目简介
基于 Spring Boot + Vue3 的社团管理系统，包含用户管理、社团管理、活动管理、场地预约、财务管理等功能。

## 技术栈
- **后端**: Java 17, Spring Boot 3.2, MyBatis-Plus, PostgreSQL/H2, JWT
- **前端**: Vue 3, Vite, Element Plus, Pinia, Vue Router
- **数据库**: H2 (开发), PostgreSQL (生产)

## 本地开发

### 后端
```bash
cd backend
# 使用 H2 内存数据库启动
./mvnw spring-boot:run
# 或使用 PostgreSQL
./mvnw spring-boot:run -Dspring.profiles.active=prod
```

### 前端
```bash
cd frontend
npm install
npm run dev
```

## 生产环境部署

### 1. 后端部署 (Railway)
1. 登录 https://railway.app
2. 新建项目，导入 GitHub 仓库
3. 添加 PostgreSQL 服务 (Supabase 免费版)
4. 配置环境变量:
   - `DB_URL`: PostgreSQL 连接地址
   - `DB_USERNAME`: 数据库用户名
   - `DB_PASSWORD`: 数据库密码
   - `JWT_SECRET`: JWT 密钥

### 2. 前端部署 (Vercel)
1. 登录 https://vercel.com
2. 导入 GitHub 仓库的 `frontend` 目录
3. 设置环境变量 `VITE_API_BASE_URL` 指向后端 API 地址
4. 自动部署

## 默认账号
- 管理员: admin / admin123
- 财务: finance / admin123
- 老师: teacher / admin123
- 学生: student / admin123
- 负责人: leader / admin123
