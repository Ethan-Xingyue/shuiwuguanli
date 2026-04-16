# 后端执行规划（基于进度文档）

关联文档: `docs/progress/2026-04-14-backend-progress.md`

## 1. 规划原则
1. 先可运行、再可联调、后做完整闭环。
2. 每阶段都有可验证输出（接口可测 + 页面可联调）。
3. 先满足核心演示路径: 登录 -> 设备/测点 -> 监控 -> 告警 -> 工单 -> Dashboard。

## 2. 本轮状态（2026-04-14 已完成）

### P0（已完成）
- [x] 建立 Spring Boot 后端工程
- [x] 完成配置层（数据库/JWT/跨域/统一异常）
- [x] 建立数据库与基础表

### P1（已完成）
- [x] 登录接口
- [x] 用户分页接口
- [x] 设备分页接口
- [x] 测点分页接口

### P2（已完成）
- [x] 实时监控与历史查询
- [x] 数据导入（CSV + Excel）
- [x] 告警管理与工单流转

### P3（已完成）
- [x] Dashboard 聚合接口
- [x] 定时模拟任务
- [x] 离线检测任务

## 3. 分阶段交付件状态

### 交付 A: 工程骨架（M1）
- [x] 可启动项目
- [x] `application.yml` 可连接 MySQL
- [x] 统一返回与异常处理生效

### 交付 B: 第一批接口（M2+M3）
- [x] `/api/auth/login`
- [x] `/api/user/page`
- [x] `/api/device/page`
- [x] `/api/point/page`

### 交付 C: 第二批接口（M4+M5）
- [x] `/api/monitor/realtime`
- [x] `/api/monitor/history`
- [x] `/api/monitor/import`
- [x] `/api/alarm/*`
- [x] `/api/workorder/*`

### 交付 D: 统计与任务（M6）
- [x] `/api/dashboard/summary`
- [x] `/api/dashboard/alarmTrend`
- [x] `/api/dashboard/workOrderStats`
- [x] `/api/dashboard/deviceStats`

## 4. 验证结果

- [x] `mvn -DskipTests package`（JDK17）编译通过
- [x] SQL 初始化脚本可用于一键建库建表与演示数据
- [x] 阶段自动 Review 已完成并出具记录

## 5. 下一步建议

1. 将前端 `mock/data.js` 逐页替换为真实 API 调用。
2. 对登录、分页、工单流转路径补最小化集成测试。
3. 进行一次完整演示彩排并记录接口字段差异。
