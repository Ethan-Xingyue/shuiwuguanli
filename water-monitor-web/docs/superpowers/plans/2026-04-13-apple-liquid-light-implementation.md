# Apple Liquid Light 全站改版 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将现有 Vue3 + Element Plus 水务平台升级为 Apple 化全站视觉体系，保持业务逻辑和路由结构不变。

**Architecture:** 采用 token 驱动的全局样式层 + 页面容器类重构 + 局部组件替换。优先通过全局 CSS 控制统一风格，再逐页收敛结构与密度。

**Tech Stack:** Vue3、Vite、Element Plus、ECharts、CSS Variables

---

### Task 1: 全局视觉系统与材质层

**Files:**
- Modify: `src/style.css`
- Modify: `src/layout/AppLayout.vue`

- [ ] Step 1: 定义颜色/圆角/阴影/动效 token，锁定右侧浅色主题
- [ ] Step 2: 设置顶栏轻玻璃、内容区实体白底
- [ ] Step 3: 统一输入、按钮、表格、标签基础样式
- [ ] Step 4: 本地构建验证

### Task 2: 样板页重构（登录/驾驶舱/告警）

**Files:**
- Modify: `src/views/login/LoginView.vue`
- Modify: `src/views/dashboard/DashboardView.vue`
- Modify: `src/views/alarm/AlarmListView.vue`

- [ ] Step 1: 登录页改为 Apple 风视觉入口
- [ ] Step 2: 驾驶舱重构为平衡密度面板
- [ ] Step 3: 告警页筛选和表格重构为高可读样式
- [ ] Step 4: 本地构建验证

### Task 3: 其余业务页全量同步

**Files:**
- Modify: `src/views/device/DeviceListView.vue`
- Modify: `src/views/point/PointListView.vue`
- Modify: `src/views/monitor/RealtimeView.vue`
- Modify: `src/views/monitor/HistoryView.vue`
- Modify: `src/views/monitor/ImportView.vue`
- Modify: `src/views/workorder/WorkOrderListView.vue`
- Modify: `src/views/system/UserManageView.vue`
- Modify: `src/views/system/RuleManageView.vue`
- Modify: `src/views/system/LogView.vue`
- Modify: `src/views/profile/ProfileView.vue`

- [ ] Step 1: 统一筛选区为轻玻璃容器
- [ ] Step 2: 统一表格和分页密度
- [ ] Step 3: 统一间距与标题信息层级
- [ ] Step 4: 本地构建验证

### Task 4: 合规检查与交付

**Files:**
- Verify: `src/**/*`

- [ ] Step 1: 检查并清除禁用项（inline style / console.log / autoplay）
- [ ] Step 2: 检查响应式场景无固定 px 宽度约束
- [ ] Step 3: 运行 `npm run build` 并记录结果
- [ ] Step 4: 输出变更说明与后续可调参数
