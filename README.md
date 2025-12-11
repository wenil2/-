# Yidong Manager 全栈系统

一套基于 **Spring Boot 3 + PostgreSQL** 与 **Vue 3 + Vite + Tailwind** 的员工日志与任务管理系统。员工可记录带 GPS 的日常工作日志，管理员可搜索、导出与分配任务，并发送提醒通知。

## 项目结构

```
├─ server/   # Spring Boot 后端
└─ web/      # Vue 3 前端
```

## 快速启动

### 后端
1. 进入 `server` 目录并安装依赖：`mvnw clean package`（或使用本地 Maven）。
2. 启动 PostgreSQL，并在 `application.yml` 中调整连接（当前默认 localhost）。
3. 运行 `YidongManagerApplication`，API 默认监听 `http://localhost:8080`。

### 前端
1. 进入 `web` 目录执行 `npm install`。
2. 运行 `npm run dev`，开发服务器默认 `http://localhost:5173`。
3. 通过 Vite 代理转发到后端 `/api`。

## 主要功能
- **员工端**：多条日志录入、GPS 定位按钮、进度汇报、任务与通知面板。
- **管理员端**：按条件搜索日志、任务分配、批量催报提醒。
- **权限**：基于角色的路由守卫与 Spring Security + JWT 保护 API。

## 待接入
- 短信 / 推送实际接口，可在 `NotificationService` 中对接。
- 更精准的 GPS / 地理编码服务，可封装在前端 `captureLocation` 或后端 Geo 模块中。
- 日志导出（CSV）与任务进度统计，可在后端新增控制器方法。

欢迎继续扩展部署脚本、CI/CD 以及移动端壳应用。