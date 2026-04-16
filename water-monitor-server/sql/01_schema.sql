CREATE DATABASE IF NOT EXISTS water_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE water_monitor;

DROP TABLE IF EXISTS wm_work_order;
DROP TABLE IF EXISTS wm_alarm;
DROP TABLE IF EXISTS wm_monitor_data;
DROP TABLE IF EXISTS wm_alarm_rule;
DROP TABLE IF EXISTS wm_point;
DROP TABLE IF EXISTS wm_device;
DROP TABLE IF EXISTS wm_notification;
DROP TABLE IF EXISTS sys_log;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_name VARCHAR(50) NOT NULL,
  role_code VARCHAR(50) NOT NULL UNIQUE,
  remark VARCHAR(200),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(50),
  role_id BIGINT,
  status TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50),
  operation_type VARCHAR(50),
  operation_content VARCHAR(500),
  operation_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  notice_type VARCHAR(50) DEFAULT 'system',
  title VARCHAR(120) NOT NULL,
  content VARCHAR(500) NOT NULL,
  biz_type VARCHAR(50),
  biz_id BIGINT,
  read_flag TINYINT DEFAULT 0 COMMENT '0未读 1已读',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_notice_user_read_time (username, read_flag, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_device (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_code VARCHAR(50) NOT NULL UNIQUE,
  device_name VARCHAR(100) NOT NULL,
  device_type VARCHAR(50) COMMENT '压力/流量/水质/液位',
  area_name VARCHAR(100),
  install_address VARCHAR(200),
  status VARCHAR(20) DEFAULT 'online' COMMENT 'online/offline/fault',
  remark VARCHAR(200),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_point (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  point_code VARCHAR(50) NOT NULL UNIQUE,
  point_name VARCHAR(100) NOT NULL,
  device_id BIGINT NOT NULL,
  metric_type VARCHAR(50) COMMENT 'pressure/flow/quality/level',
  unit VARCHAR(20),
  upper_limit DECIMAL(10,4),
  lower_limit DECIMAL(10,4),
  enabled TINYINT DEFAULT 1,
  CONSTRAINT fk_point_device FOREIGN KEY (device_id) REFERENCES wm_device (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_alarm_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_name VARCHAR(100),
  rule_type VARCHAR(50) COMMENT 'threshold/mutation/freeze/offline',
  metric_type VARCHAR(50),
  threshold_value DECIMAL(10,4),
  enabled TINYINT DEFAULT 1,
  remark VARCHAR(200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_monitor_data (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id BIGINT NOT NULL,
  point_id BIGINT NOT NULL,
  collect_time DATETIME NOT NULL,
  metric_value DECIMAL(10,4),
  data_status VARCHAR(20) DEFAULT 'normal' COMMENT 'normal/abnormal',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_point_time (point_id, collect_time),
  CONSTRAINT fk_monitor_device FOREIGN KEY (device_id) REFERENCES wm_device (id),
  CONSTRAINT fk_monitor_point FOREIGN KEY (point_id) REFERENCES wm_point (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_alarm (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  alarm_code VARCHAR(50) UNIQUE,
  device_id BIGINT,
  point_id BIGINT,
  alarm_type VARCHAR(50),
  alarm_level VARCHAR(20) COMMENT 'low/medium/high',
  alarm_content VARCHAR(500),
  alarm_status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/confirmed/processing/closed',
  alarm_time DATETIME,
  close_time DATETIME,
  CONSTRAINT fk_alarm_device FOREIGN KEY (device_id) REFERENCES wm_device (id),
  CONSTRAINT fk_alarm_point FOREIGN KEY (point_id) REFERENCES wm_point (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE wm_work_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  work_order_code VARCHAR(50) UNIQUE,
  source_alarm_id BIGINT,
  title VARCHAR(200),
  content TEXT,
  assignee_id BIGINT,
  status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/assigned/processing/finished/closed',
  handle_result TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  finish_time DATETIME,
  CONSTRAINT fk_work_alarm FOREIGN KEY (source_alarm_id) REFERENCES wm_alarm (id),
  CONSTRAINT fk_work_user FOREIGN KEY (assignee_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
