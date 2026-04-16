USE water_monitor;

SET SESSION cte_max_recursion_depth = 10000;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE wm_work_order;
TRUNCATE TABLE wm_alarm;
TRUNCATE TABLE wm_monitor_data;
TRUNCATE TABLE sys_log;
SET FOREIGN_KEY_CHECKS = 1;

SET @start_time = DATE_SUB(DATE_FORMAT(NOW(), '%Y-%m-%d 00:00:00'), INTERVAL 30 DAY);

INSERT INTO wm_monitor_data (device_id, point_id, collect_time, metric_value, data_status, create_time)
WITH RECURSIVE seq AS (
    SELECT 0 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 8639
),
series AS (
    SELECT
        p.device_id,
        p.id AS point_id,
        p.upper_limit,
        p.lower_limit,
        TIMESTAMPADD(MINUTE, seq.n * 5, @start_time) AS collect_time,
        ROUND(
            CASE
                WHEN MOD(seq.n + p.id * 7, 577) = 0 THEN p.upper_limit + (p.upper_limit - p.lower_limit) * (0.15 + RAND() * 0.25)
                WHEN MOD(seq.n + p.id * 11, 719) = 0 THEN p.lower_limit - (p.upper_limit - p.lower_limit) * (0.15 + RAND() * 0.25)
                ELSE ((p.upper_limit + p.lower_limit) / 2)
                     + SIN((seq.n + p.id * 13) / 26) * ((p.upper_limit - p.lower_limit) / 3)
                     + (RAND() - 0.5) * ((p.upper_limit - p.lower_limit) / 8)
            END,
            4
        ) AS metric_value
    FROM wm_point p
    JOIN seq
    WHERE p.enabled = 1
)
SELECT
    device_id,
    point_id,
    collect_time,
    metric_value,
    CASE WHEN metric_value > upper_limit OR metric_value < lower_limit THEN 'abnormal' ELSE 'normal' END AS data_status,
    collect_time
FROM series;

INSERT INTO wm_alarm (
    alarm_code,
    device_id,
    point_id,
    alarm_type,
    alarm_level,
    alarm_content,
    alarm_status,
    alarm_time,
    close_time
)
WITH abnormal_ranked AS (
    SELECT
        md.device_id,
        md.point_id,
        md.collect_time,
        md.metric_value,
        p.upper_limit,
        p.lower_limit,
        p.point_name,
        p.unit,
        ROW_NUMBER() OVER (PARTITION BY md.point_id, DATE(md.collect_time) ORDER BY md.collect_time DESC) AS rn
    FROM wm_monitor_data md
    JOIN wm_point p ON p.id = md.point_id
    WHERE md.data_status = 'abnormal'
)
SELECT
    CONCAT('A', DATE_FORMAT(collect_time, '%Y%m%d'), LPAD(ROW_NUMBER() OVER (ORDER BY collect_time), 4, '0')) AS alarm_code,
    device_id,
    point_id,
    CASE WHEN metric_value > upper_limit THEN '越上限' ELSE '低于下限' END AS alarm_type,
    CASE WHEN metric_value > upper_limit THEN 'high' ELSE 'medium' END AS alarm_level,
    CASE
        WHEN metric_value > upper_limit THEN CONCAT(point_name, '超上限，当前值 ', metric_value, ' ', unit)
        ELSE CONCAT(point_name, '低于下限，当前值 ', metric_value, ' ', unit)
    END AS alarm_content,
    CASE
        WHEN collect_time >= NOW() - INTERVAL 1 DAY THEN 'pending'
        WHEN collect_time >= NOW() - INTERVAL 3 DAY THEN 'processing'
        WHEN collect_time >= NOW() - INTERVAL 7 DAY THEN 'confirmed'
        ELSE 'closed'
    END AS alarm_status,
    collect_time,
    CASE WHEN collect_time < NOW() - INTERVAL 7 DAY THEN collect_time + INTERVAL 2 HOUR ELSE NULL END AS close_time
FROM abnormal_ranked
WHERE rn = 1
ORDER BY collect_time DESC
LIMIT 300;

INSERT INTO wm_alarm (
    alarm_code,
    device_id,
    point_id,
    alarm_type,
    alarm_level,
    alarm_content,
    alarm_status,
    alarm_time,
    close_time
)
WITH RECURSIVE offseq AS (
    SELECT 0 AS n
    UNION ALL
    SELECT n + 1 FROM offseq WHERE n < 19
)
SELECT
    CONCAT('A', DATE_FORMAT(DATE_SUB(NOW(), INTERVAL (n + 1) HOUR), '%Y%m%d'), '9', LPAD(n + 1, 3, '0')),
    d.id,
    NULL,
    '离线',
    'high',
    CONCAT(d.device_name, ' 设备离线超过 10 分钟'),
    CASE
        WHEN n < 4 THEN 'pending'
        WHEN n < 10 THEN 'processing'
        ELSE 'closed'
    END,
    DATE_SUB(NOW(), INTERVAL (n + 1) HOUR),
    CASE WHEN n >= 10 THEN DATE_SUB(NOW(), INTERVAL n HOUR) ELSE NULL END
FROM offseq
JOIN wm_device d ON d.id = (n MOD 5) + 1;

INSERT INTO wm_work_order (
    work_order_code,
    source_alarm_id,
    title,
    content,
    assignee_id,
    status,
    handle_result,
    create_time,
    finish_time
)
WITH source_alarm AS (
    SELECT
        a.id,
        a.alarm_time,
        a.alarm_status,
        d.device_name,
        ROW_NUMBER() OVER (ORDER BY a.alarm_time DESC) AS rn
    FROM wm_alarm a
    JOIN wm_device d ON d.id = a.device_id
)
SELECT
    CONCAT('W', DATE_FORMAT(alarm_time, '%Y%m%d'), LPAD(rn, 4, '0')),
    id,
    CONCAT(device_name, ' 异常处理工单'),
    CONCAT('请核查 ', device_name, ' 对应告警并反馈处理结果。'),
    CASE WHEN MOD(rn, 2) = 0 THEN 2 ELSE 3 END AS assignee_id,
    CASE
        WHEN alarm_status = 'pending' THEN 'assigned'
        WHEN alarm_status = 'processing' THEN 'processing'
        WHEN alarm_status = 'confirmed' THEN 'finished'
        ELSE 'closed'
    END AS status,
    CASE WHEN alarm_status IN ('confirmed', 'closed') THEN '已处理并回填结果' ELSE NULL END AS handle_result,
    alarm_time + INTERVAL 15 MINUTE,
    CASE WHEN alarm_status IN ('confirmed', 'closed') THEN alarm_time + INTERVAL 2 HOUR ELSE NULL END AS finish_time
FROM source_alarm
WHERE rn <= 120;

INSERT INTO sys_log (username, operation_type, operation_content, operation_time)
VALUES
('admin', '数据初始化', CONCAT('生成监测数据 ', (SELECT COUNT(*) FROM wm_monitor_data), ' 条'), NOW()),
('admin', '数据初始化', CONCAT('生成告警数据 ', (SELECT COUNT(*) FROM wm_alarm), ' 条'), NOW()),
('admin', '数据初始化', CONCAT('生成工单数据 ', (SELECT COUNT(*) FROM wm_work_order), ' 条'), NOW());
