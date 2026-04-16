# water-monitor-server

城市水务异常监测平台后端（JDK17 + Spring Boot 3 + MySQL 8）。

## 1. 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.0+

## 2. 初始化数据库

```sql
SOURCE sql/01_schema.sql;
SOURCE sql/02_seed.sql;
```

默认数据库连接可在 `src/main/resources/application.yml` 修改：

- url: `jdbc:mysql://127.0.0.1:3306/water_monitor`
- username: `root`
- password: `root`

## 3. 启动项目

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
$env:Path="$env:JAVA_HOME\\bin;$env:Path"
mvn spring-boot:run
```

## 4. 默认账号

- 管理员：`admin / admin123`
- 监控员：`monitor / admin123`
- 运维人员：`operator / admin123`

## 5. 已实现接口范围

- 认证：`/api/auth/*`
- 用户/日志：`/api/user/*`、`/api/system/log/page`
- 设备：`/api/device/*`
- 测点：`/api/point/*`
- 监测：`/api/monitor/realtime`、`/api/monitor/history`、`/api/monitor/import`
- 告警：`/api/alarm/*`
- 工单：`/api/workorder/*`
- 规则：`/api/rule/*`
- Dashboard：`/api/dashboard/*`
- 健康检查：`/api/health`

## 6. 定时任务说明

默认关闭：

- `task.simulate-enabled=false`（模拟采样）
- `task.offline-check-enabled=false`（离线检测）

按需在 `application.yml` 打开。
