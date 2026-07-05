# pet-mall 前后端分离结构

现在项目已补充 `cw` 同款结构：

```text
pet-mall/
├── backend/      # Spring Boot 后端，复制自原 pet-mall
├── frontend/     # Vite + Vue 3 前端
├── src/          # 原项目保留，兼容旧启动方式
└── pom.xml       # 原项目保留
```

## 启动顺序

1. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

2. 启动前端：

```bash
cd frontend
npm install
npm run dev
```

3. 打开页面：

```text
http://localhost:8081/#/home
```

管理员后台：

```text
http://localhost:8081/#/admin/login
```

## 默认账号

- 普通用户：`user1 / user1`
- 商家：`seller1 / seller1`
- 管理员：`admin1 / admin1`
