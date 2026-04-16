package com.water.monitor.alarm;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.alarm.dto.AlarmPageQuery;
import com.water.monitor.entity.WmAlarm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface AlarmMapper extends BaseMapper<WmAlarm> {

    @Select({"<script>",
            "SELECT a.id, a.alarm_code AS code, d.device_name AS deviceName, p.point_name AS pointName,",
            "a.alarm_type AS alarmType,",
            "CASE a.alarm_level WHEN 'high' THEN '高' WHEN 'medium' THEN '中' ELSE '低' END AS level,",
            "a.alarm_content AS content, a.alarm_time AS alarmTime,",
            "CASE a.alarm_status WHEN 'pending' THEN '未处理' WHEN 'confirmed' THEN '已确认' WHEN 'processing' THEN '处理中' ELSE '已关闭' END AS status ",
            "FROM wm_alarm a ",
            "LEFT JOIN wm_device d ON a.device_id = d.id ",
            "LEFT JOIN wm_point p ON a.point_id = p.id ",
            "<where>",
            "<if test='q.code != null and q.code != \"\"'> AND a.alarm_code LIKE CONCAT('%', #{q.code}, '%') </if>",
            "<if test='q.deviceName != null and q.deviceName != \"\"'> AND d.device_name LIKE CONCAT('%', #{q.deviceName}, '%') </if>",
            "<if test='q.alarmType != null and q.alarmType != \"\"'> AND a.alarm_type = #{q.alarmType} </if>",
            "<if test='q.level != null and q.level != \"\"'>",
            "  AND a.alarm_level = CASE #{q.level} WHEN '高' THEN 'high' WHEN '中' THEN 'medium' ELSE 'low' END",
            "</if>",
            "<if test='q.status != null and q.status != \"\"'>",
            "  AND a.alarm_status = CASE #{q.status} WHEN '未处理' THEN 'pending' WHEN '已确认' THEN 'confirmed' WHEN '处理中' THEN 'processing' ELSE 'closed' END",
            "</if>",
            "</where>",
            "ORDER BY a.id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectAlarmPage(Page<Map<String, Object>> page, @Param("q") AlarmPageQuery q);

    @Select("SELECT a.id, a.alarm_code AS code, d.device_name AS deviceName, p.point_name AS pointName, a.alarm_type AS alarmType, a.alarm_level AS level, a.alarm_content AS content, a.alarm_time AS alarmTime, a.alarm_status AS status FROM wm_alarm a LEFT JOIN wm_device d ON a.device_id = d.id LEFT JOIN wm_point p ON a.point_id = p.id WHERE a.id = #{id}")
    Map<String, Object> selectAlarmDetail(@Param("id") Long id);
}
