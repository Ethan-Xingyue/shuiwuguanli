USE water_monitor;

SET FOREIGN_KEY_CHECKS=0;
TRUNCATE TABLE wm_work_order;
TRUNCATE TABLE wm_alarm;
TRUNCATE TABLE wm_monitor_data;
TRUNCATE TABLE wm_alarm_rule;
TRUNCATE TABLE wm_point;
TRUNCATE TABLE wm_device;
TRUNCATE TABLE sys_log;
TRUNCATE TABLE sys_user;
TRUNCATE TABLE sys_role;
SET FOREIGN_KEY_CHECKS=1;

INSERT INTO sys_role (id, role_name, role_code, remark, create_time) VALUES
(1, '管理员', 'admin', '系统全量权限', '2026-03-01 08:00:00'),
(2, '监控员', 'monitor', '监控与告警处理', '2026-03-01 08:00:00'),
(3, '运维人员', 'operator', '工单执行', '2026-03-01 08:00:00');

INSERT INTO sys_user (id, username, password, real_name, role_id, status, create_time) VALUES
(1, 'admin', '$2b$12$hckqDUW9a/81hxdjxi4s6.LTHZ3TYiiXoYcX9sRLbKhahlS7sqkza', '系统管理员', 1, 1, '2026-03-01 08:00:00'),
(2, 'monitor', '$2b$12$hckqDUW9a/81hxdjxi4s6.LTHZ3TYiiXoYcX9sRLbKhahlS7sqkza', '监控值班员', 2, 1, '2026-03-05 09:30:00'),
(3, 'operator', '$2b$12$hckqDUW9a/81hxdjxi4s6.LTHZ3TYiiXoYcX9sRLbKhahlS7sqkza', '现场运维员', 3, 1, '2026-03-06 15:18:00');

INSERT INTO wm_device (id, device_code, device_name, device_type, area_name, install_address, status, remark, create_time) VALUES
(1, 'D001', '西门泵站-01', '压力', '西城区', '西门供水管网 A 段', 'online', '主干管压力监测', '2026-03-01 10:20:00'),
(2, 'D002', '东区流量计-02', '流量', '东城区', '东环路 18 号', 'offline', '重点管段流量计', '2026-03-03 09:12:10'),
(3, 'D003', '南水厂余氯-03', '水质', '南城区', '南水厂二级沉淀池', 'fault', '消毒段余氯监测', '2026-03-06 08:05:00'),
(4, 'D004', '北区液位监测-04', '液位', '北城区', '北区高位水池', 'online', '高位水池液位监测', '2026-03-10 14:28:20'),
(5, 'D005', '开发区流量计-11', '流量', '开发区', '科创大道主干线', 'online', '开发区新装设备', '2026-03-14 12:40:51');

INSERT INTO wm_point (id, point_code, point_name, device_id, metric_type, unit, upper_limit, lower_limit, enabled) VALUES
(1, 'P001', '西门主压', 1, '压力', 'MPa', 0.4800, 0.2100, 1),
(2, 'P002', '东环流量', 2, '流量', 'm3/h', 140.0000, 25.0000, 1),
(3, 'P003', '南厂余氯', 3, '水质', 'mg/L', 1.2000, 0.3000, 1),
(4, 'P004', '北区液位', 4, '液位', 'm', 8.0000, 2.0000, 1),
(5, 'P005', '开发区主线流量', 5, '流量', 'm3/h', 160.0000, 35.0000, 1);

INSERT INTO wm_alarm_rule (id, rule_name, rule_type, metric_type, threshold_value, enabled, remark) VALUES
(1, '压力阈值规则', 'threshold', '压力', 0.0000, 1, '按测点上下限判定'),
(2, '流量突变规则', 'mutation', '流量', 25.0000, 1, '两次采样差值大于 25'),
(3, '离线规则', 'offline', '全部', 10.0000, 1, '超过 10 分钟无数据');

INSERT INTO wm_monitor_data (id, device_id, point_id, collect_time, metric_value, data_status, create_time) VALUES
(1, 1, 1, '2026-04-14 08:00:00', 0.3400, 'normal', '2026-04-14 08:00:01'),
(2, 1, 1, '2026-04-14 08:05:00', 0.3500, 'normal', '2026-04-14 08:05:01'),
(3, 1, 1, '2026-04-14 08:10:00', 0.4300, 'normal', '2026-04-14 08:10:01'),
(4, 1, 1, '2026-04-14 08:15:00', 0.5100, 'abnormal', '2026-04-14 08:15:01'),
(5, 2, 2, '2026-04-14 08:15:00', 84.2000, 'normal', '2026-04-14 08:15:01'),
(6, 3, 3, '2026-04-14 08:14:00', 0.2900, 'abnormal', '2026-04-14 08:14:01'),
(7, 4, 4, '2026-04-14 08:16:00', 4.5000, 'normal', '2026-04-14 08:16:01'),
(8, 5, 5, '2026-04-14 08:16:00', 72.3000, 'normal', '2026-04-14 08:16:01');

INSERT INTO wm_alarm (id, alarm_code, device_id, point_id, alarm_type, alarm_level, alarm_content, alarm_status, alarm_time, close_time) VALUES
(1, 'A20260414001', 1, 1, '越上限', 'high', '压力超上限，当前值 0.51 MPa', 'pending', '2026-04-14 08:15:00', NULL),
(2, 'A20260414002', 3, 3, '低于下限', 'medium', '余氯低于下限，当前值 0.29 mg/L', 'processing', '2026-04-14 08:14:00', NULL),
(3, 'A20260413009', 4, 4, '离线', 'high', '设备离线超过 10 分钟', 'confirmed', '2026-04-13 21:11:02', NULL),
(4, 'A20260413001', 5, 5, '突变', 'medium', '流量突变，变化量 37 m3/h', 'closed', '2026-04-13 10:30:16', '2026-04-13 11:00:00');

INSERT INTO wm_work_order (id, work_order_code, source_alarm_id, title, content, assignee_id, status, handle_result, create_time, finish_time) VALUES
(1, 'W20260414001', 1, '西门泵站压力异常处理', '核查泵站阀门与传感器状态', 3, 'processing', NULL, '2026-04-14 08:20:30', NULL),
(2, 'W20260413007', 3, '北区液位离线检查', '检查北区液位设备供电与网络', 3, 'finished', '已恢复供电并重启设备，数据恢复正常', '2026-04-13 21:20:10', '2026-04-13 23:05:44'),
(3, 'W20260412003', 4, '开发区流量突变核查', '复核阀门状态与流量数据', 2, 'closed', '排查后确认瞬时波动，已恢复稳定', '2026-04-12 14:30:06', '2026-04-12 17:12:28');

INSERT INTO sys_log (id, username, operation_type, operation_content, operation_time) VALUES
(1, 'admin', '新增设备', '新增设备 D005 开发区流量计-11', '2026-04-13 08:12:26'),
(2, 'monitor', '确认告警', '确认告警 A20260413009', '2026-04-13 21:13:48'),
(3, 'operator', '完成工单', '完成工单 W20260413007', '2026-04-13 23:05:44');
