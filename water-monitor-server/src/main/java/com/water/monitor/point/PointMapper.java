package com.water.monitor.point;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.point.dto.PointPageQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PointMapper extends BaseMapper<WmPoint> {

    @Select({"<script>",
            "SELECT p.id, p.point_code AS code, p.point_name AS name, d.device_name AS device, p.metric_type AS metricType, ",
            "p.unit, p.upper_limit AS upper, p.lower_limit AS lower, p.enabled ",
            "FROM wm_point p LEFT JOIN wm_device d ON p.device_id = d.id ",
            "<where>",
            "<if test='q.deviceId != null'> AND p.device_id = #{q.deviceId} </if>",
            "<if test='q.name != null and q.name != \"\"'> AND p.point_name LIKE CONCAT('%', #{q.name}, '%') </if>",
            "<if test='q.metricType != null and q.metricType != \"\"'> AND p.metric_type = #{q.metricType} </if>",
            "<if test='q.enabled != null'> AND p.enabled = #{q.enabled} </if>",
            "</where>",
            "ORDER BY p.id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectPointPage(Page<Map<String, Object>> page, @Param("q") PointPageQuery q);

    @Select("SELECT id AS value, device_name AS label FROM wm_device ORDER BY id")
    List<Map<String, Object>> selectDeviceOptions();
}
