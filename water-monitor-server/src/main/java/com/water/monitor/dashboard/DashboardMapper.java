package com.water.monitor.dashboard;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    @Select("SELECT COUNT(*) FROM wm_device")
    Long countDevices();

    @Select("SELECT COUNT(*) FROM wm_device WHERE status = 'online'")
    Long countOnlineDevices();

    @Select("SELECT COUNT(*) FROM wm_device WHERE status = 'offline'")
    Long countOfflineDevices();

    @Select("SELECT COUNT(*) FROM wm_alarm WHERE DATE(alarm_time) = CURRENT_DATE")
    Long countTodayAlarms();

    @Select("SELECT COUNT(*) FROM wm_work_order WHERE status IN ('pending','assigned','processing')")
    Long countPendingWorkOrders();

    @Select("SELECT DATE_FORMAT(day, '%m-%d') AS date, total FROM (SELECT DATE(alarm_time) AS day, COUNT(*) AS total FROM wm_alarm WHERE alarm_time >= DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY) GROUP BY DATE(alarm_time)) t ORDER BY day")
    List<Map<String, Object>> alarmTrend();

    @Select("SELECT CASE alarm_type WHEN '越上限' THEN '越上限' WHEN '低于下限' THEN '低于下限' WHEN '突变' THEN '突变' WHEN '冻结' THEN '冻结' ELSE '离线' END AS name, COUNT(*) AS value FROM wm_alarm GROUP BY alarm_type")
    List<Map<String, Object>> alarmTypeStats();

    @Select("SELECT CASE status WHEN 'pending' THEN '待处理' WHEN 'assigned' THEN '已派单' WHEN 'processing' THEN '处理中' WHEN 'finished' THEN '已完成' ELSE '已关闭' END AS name, COUNT(*) AS value FROM wm_work_order GROUP BY status")
    List<Map<String, Object>> workOrderStats();

    @Select("SELECT area_name AS area, ROUND(SUM(CASE WHEN status='online' THEN 1 ELSE 0 END) * 100 / COUNT(*), 0) AS rate FROM wm_device GROUP BY area_name ORDER BY area_name")
    List<Map<String, Object>> areaOnlineRate();
}
