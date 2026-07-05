# 宠物商城前端 — pet-mall-frontend

这个目录按 `cw/frontend` 的格式整理，是 `pet-mall` 的 Vite + Vue 3 前后端分离前端。

## 启动

```bash
npm install
npm run dev
```

默认访问：

- 前台商城：`http://localhost:8081/#/home`
- 商家中心：`http://localhost:8081/#/merchant`
- 管理员后台：`http://localhost:8081/#/admin/login`

默认账号：

- 普通用户：`user1 / user1`
- 商家：`seller1 / seller1`
- 管理员：`admin1 / admin1`

## 后端

后端默认运行在 `http://127.0.0.1:8080`，开发环境由 `vite.config.js` 将 `/api`、`/images`、`/uploads` 代理到后端。

## 结构

```text
src/
├── api/          # API 接口封装
├── components/   # 公共组件
├── pages/        # 页面组件：home、merchant、admin
├── router/       # Vue Router
├── stores/       # Pinia 状态
├── utils/        # axios 请求封装
├── App.vue
├── main.js
└── style.css
```
