# 城市水务异常监测平台 - 后端进度文档

更新日期: 2026-04-14  
技术栈: JDK17 + Spring Boot 3.x + MySQL 8 + MyBatis-Plus + JWT

---

## 1. 项目目标
在现有前端页面基础上，完成可联调后端，实现从登录认证到告警工单闭环的完整演示链路。

## 2. 当前进度快照

| 模块 | 当前状态 | 进度 | 备注 |
|---|---|---:|---|
| 前端 UI（静态数据） | 已完成 | 100% | 全站已统一视觉风格并可构建 |
| 后端工程初始化 | 已完成 | 100% | Spring Boot 3 + MyBatis-Plus + JWT |
| 数据库建模与初始化 | 已完成 | 100% | 建表脚本 + 演示种子数据 |
| 认证与用户模块 | 已完成 | 100% | 登录、用户 CRUD、密码变更、日志 |
| 设备与测点模块 | 已完成 | 100% | 设备/测点分页 CRUD 与选项接口 |
| 监控与历史模块 | 已完成 | 100% | 实时、历史、CSV/Excel 导入 |
| 告警与工单模块 | 已完成 | 100% | 告警处理、转工单、工单流转 |
| Dashboard 统计模块 | 已完成 | 100% | 汇总、趋势、分布图所需接口 |
| 定时任务模块 | 已完成 | 100% | 模拟采样、离线检测（开关可控） |
| 通知与 WebSocket 模块 | 已完成 | 100% | 站内通知 + 未读数实时推送 |

整体后端进度: **100%**

---

## 3. 分阶段执行与自动 Review 结论

### M1: 基础骨架与配置（完成）
- [x] 初始化工程、统一返回、全局异常、跨域、分页插件
- [x] `application.yml` 与健康检查接口
- [x] Review 结论: 构建与启动配置可用；JDK17 编译通过

### M2: 认证与系统管理（完成）
- [x] 登录/退出、JWT 拦截
- [x] 用户分页与增删改、角色下拉、操作日志
- [x] 补充安全修复: 增加个人改密（校验原密码/长度），避免弱改密流程
- [x] Review 结论: 鉴权链路完整，密码存储全量 BCrypt

### M3: 设备与测点（完成）
- [x] 设备 CRUD + 分页 + 详情
- [x] 测点 CRUD + 分页 + 按设备筛选
- [x] Review 结论: 删除前依赖校验已加，避免脏数据

### M4: 监控数据（完成）
- [x] 实时与历史查询
- [x] CSV/Excel 导入
- [x] 导入后自动触发告警检测
- [x] Review 结论: 导入异常行分级返回，失败不阻断整体导入

### M5: 告警与工单闭环（完成）
- [x] 告警分页、详情、确认、关闭、转工单
- [x] 工单派单、接单、完成、关闭
- [x] 补充逻辑修复: 告警去重、状态联动（工单状态同步告警）
- [x] Review 结论: 闭环流程可演示

### M6: Dashboard 与任务（完成）
- [x] 汇总、趋势、分布接口
- [x] 数据模拟任务与离线检测任务
- [x] 补充规则修复: 增加突变/冻结检测；离线阈值支持规则优先
- [x] Review 结论: 看板与任务链路齐全，默认关闭任务避免演示污染

---

## 4. 关键输出清单

- 后端工程: `water-monitor-server`
- 配置文件: `src/main/resources/application.yml`
- 建表脚本: `sql/01_schema.sql`
- 种子数据: `sql/02_seed.sql`
- 启动说明: `README.md`

---

## 5. 最终验证

- [x] 使用 JDK17 执行 `mvn -DskipTests package`
- [x] 结果: `BUILD SUCCESS`
- [x] 代码扫描: 无 `TODO/FIXME/HACK` 残留

---

## 6. 联调阶段状态（2026-04-14 13:35）

- [x] 前端 API 模块已完成真实接口切换（不再依赖 `mock/data.js`）。
- [x] 已完成主链路联调验证：登录 -> 设备/测点 -> 监控 -> 告警 -> 工单 -> Dashboard。
- [x] 已执行接口冒烟与动作验证（分页、CRUD、告警确认、工单接单/完成、用户重置密码）。

### 联调自动 Review（本轮）

1. 发现问题：`/api/dashboard/alarmTrend` 在 MySQL `only_full_group_by` 模式下报错 500。  
   - 原因：`DATE_FORMAT(alarm_time)` 与 `GROUP BY DATE(alarm_time)` 组合在严格 SQL 模式下不兼容。
   - 修复：改为子查询先按 `DATE(alarm_time)` 聚合，再在外层做 `DATE_FORMAT`。
   - 结果：接口恢复正常，Dashboard 趋势图可返回数据。

2. 回归结果：
   - 后端：`mvn -DskipTests package`（JDK17）通过。
   - 前端：`npm run build` 通过。
   - 联调：多角色登录 + 核心业务动作全部通过。

## 7. 下一步建议

1. 执行一次页面级人工走查（重点看导入失败行展示、异常提示文案、时间格式一致性）。
2. 按演示角色准备固定脚本（admin/monitor/operator）以支持现场演示。
3. 视需要补充最小化集成测试脚本，纳入交付文档。

## 8. 通知 MVP 阶段（2026-04-14 15:30）

- [x] 后端新增通知表 `wm_notification`，并接入告警/工单关键动作触发通知。
- [x] 新增通知 REST 接口：
  - `GET /api/notification/unreadCount`
  - `GET /api/notification/page`
  - `POST /api/notification/read/{id}`
  - `POST /api/notification/readAll`
- [x] 新增 WebSocket 端点：`/ws/notifications`（JWT 握手鉴权）。
- [x] 前端顶栏铃铛改为真实通知面板（未读角标 + 标记已读 + 全部已读）。
- [x] 完成断线重连与会话关闭处理（退出登录时断开通知连接）。

### 本阶段自动 Review 与修复

1. **部署可配置性修复**
   - 问题：CORS 与 WebSocket Origin 白名单硬编码本地地址，不利于上线域名切换。
   - 修复：改为 `application.yml` 中 `app.cors.allowed-origins` 统一配置，HTTP CORS 与 WS 共用。
2. **前端连接健壮性修复**
   - 问题：当 `VITE_API_BASE_URL` 带 `/api` 前缀时，WebSocket 地址可能拼接错误。
   - 修复：前端支持 `VITE_WS_BASE_URL`，并在无该变量时自动从 API 基地址推导并去除 `/api` 后缀。
3. **接入文档补充**
   - 新增 `water-monitor-server/docs/websocket-integration.md`，包含本地接入、Nginx 反代、101 验证步骤。
