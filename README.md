# 棋牌馆管理系统

一个完整的棋牌馆管理系统，包含小程序用户端和 Web 后台管理端。

## 项目结构

```
chess-room-system/
├── backend/                    # Spring Boot 后端服务
├── admin-web/                  # Vue3 Web 后台管理端
├── user-miniprogram/           # uni-app 小程序用户端
└── README.md
```

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- MyBatis-Plus
- SQLite
- JWT 认证

### 后台管理端
- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- ECharts

### 小程序端
- uni-app (Vue 3)
- Pinia

## 功能模块

### 用户管理
- 微信授权登录（模拟）
- 用户信息维护
- 会员等级管理

### 包间管理
- 包间信息 CRUD
- 实时状态显示
- 在线预约

### 计费结算
- 开台计时
- 自动计费
- 模拟支付

### 数据统计
- 营业收入统计
- 包间使用率分析

## 快速开始

### 1. 启动后端服务

```bash
cd backend
# 确保 Java 17 环境
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

默认管理员账号：`admin` / `admin123`

### 2. 启动后台管理端

```bash
cd admin-web
npm install
npm run dev
```

后台管理将在 http://localhost:3000 启动

### 3. 启动小程序端

```bash
cd user-miniprogram
npm install

# H5 开发模式
npm run dev:h5

# 微信小程序开发
npm run dev:mp-weixin
```

H5 开发模式将在 http://localhost:3001 启动

## 数据库说明

项目使用 SQLite 数据库，首次启动会自动初始化数据库和示例数据。

数据库文件位置：`backend/data/chessroom.db`

### 初始数据

- **管理员账号**：admin / admin123
- **会员等级**：普通会员、银卡会员、金卡会员、钻石会员
- **示例包间**：5 个不同类型的包间

## API 接口

| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| 认证 | /api/auth/wx-login | POST | 微信登录 |
| 认证 | /api/auth/admin-login | POST | 管理员登录 |
| 用户 | /api/users | GET | 用户列表 |
| 用户 | /api/users/profile | GET/PUT | 当前用户信息 |
| 会员 | /api/member-levels | CRUD | 会员等级管理 |
| 包间 | /api/rooms | CRUD | 包间管理 |
| 包间 | /api/rooms/public/status | GET | 实时状态（公开） |
| 预约 | /api/reservations | GET/POST | 预约列表/创建 |
| 预约 | /api/reservations/my | GET | 我的预约 |
| 订单 | /api/orders | GET/POST | 订单列表/创建 |
| 订单 | /api/orders/{id}/end | POST | 结台 |
| 订单 | /api/orders/{id}/pay | POST | 支付 |
| 统计 | /api/stats/overview | GET | 统计概览 |

## 注意事项

1. **微信登录**：当前为模拟实现，实际使用需配置微信小程序 AppID
2. **支付功能**：当前为模拟支付，实际使用需对接微信支付接口
3. **小程序 tabbar 图标**：需要自行添加 PNG 格式图标到 `user-miniprogram/src/static/tabbar/` 目录

## 开发者

毕设项目
