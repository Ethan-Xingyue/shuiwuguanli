package com.water.monitor.monitor;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.entity.WmMonitorData;
import com.water.monitor.monitor.dto.HistoryQuery;
import com.water.monitor.monitor.dto.RealtimeQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface MonitorDataMapper extends BaseMapper<WmMonitorData> {

    @Select({"<script>",
            "SELECT d.device_name AS deviceName, p.point_name AS pointName, p.metric_type AS metricType,",
            "m.metric_value AS value, p.unit, p.upper_limit AS upper, p.lower_limit AS lower, m.collect_time AS collectTime,",
            "CASE WHEN m.metric_value &gt; p.upper_limit OR m.metric_value &lt; p.lower_limit THEN 'abnormal' ELSE 'normal' END AS status ",
            "FROM wm_monitor_data m ",
            "JOIN wm_point p ON m.point_id = p.id ",
            "JOIN wm_device d ON m.device_id = d.id ",
            "<where>",
            "<if test='deviceId != null'> AND m.device_id = #{deviceId} </if>",
            "<if test='pointId != null'> AND m.point_id = #{pointId} </if>",
            "</where>",
            "ORDER BY m.collect_time DESC",
            "LIMIT #{count}",
            "</script>"})
    List<Map<String, Object>> selectRecentForAi(@Param("deviceId") Long deviceId,
                                                @Param("pointId") Long pointId,
                                                @Param("count") int count);

    @Select({"<script>",
            "SELECT d.device_name AS deviceName, p.point_name AS pointName, p.metric_type AS metricType,",
            "m.metric_value AS value, p.unit, p.upper_limit AS upper, p.lower_limit AS lower, m.collect_time AS collectTime,",
            "CASE WHEN m.metric_value &gt; p.upper_limit OR m.metric_value &lt; p.lower_limit THEN 'abnormal' ELSE 'normal' END AS status ",
            "FROM wm_monitor_data m ",
            "JOIN wm_point p ON m.point_id = p.id ",
            "JOIN wm_device d ON m.device_id = d.id ",
            "JOIN (SELECT point_id, MAX(collect_time) AS max_time FROM wm_monitor_data GROUP BY point_id) lm ",
            "ON m.point_id = lm.point_id AND m.collect_time = lm.max_time ",
            "<where>",
            "<if test='q.area != null and q.area != \"\"'> AND d.area_name = #{q.area} </if>",
            "<if test='q.deviceName != null and q.deviceName != \"\"'> AND d.device_name = #{q.deviceName} </if>",
            "<if test='q.metricType != null and q.metricType != \"\"'> AND p.metric_type = #{q.metricType} </if>",
            "</where>",
            "ORDER BY m.collect_time DESC",
            "</script>"})
    List<Map<String, Object>> selectRealtimeRows(@Param("q") RealtimeQuery q);

    @Select({"<script>",
            "SELECT m.id, m.collect_time AS time, m.metric_value AS value, p.unit,",
            "CASE WHEN m.metric_value &gt; p.upper_limit OR m.metric_value &lt; p.lower_limit THEN '异常' ELSE '正常' END AS status ",
            "FROM wm_monitor_data m JOIN wm_point p ON m.point_id = p.id ",
            "<where>",
            "<if test='q.deviceId != null'> AND m.device_id = #{q.deviceId} </if>",
            "<if test='q.pointId != null'> AND m.point_id = #{q.pointId} </if>",
            "<if test='q.startTime != null'> AND m.collect_time &gt;= #{q.startTime} </if>",
            "<if test='q.endTime != null'> AND m.collect_time &lt;= #{q.endTime} </if>",
            "</where>",
            "ORDER BY m.collect_time DESC",
            "</script>"})
    IPage<Map<String, Object>> selectHistoryPage(Page<Map<String, Object>> page, @Param("q") HistoryQuery q);
}
