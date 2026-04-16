package com.water.monitor.device;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.device.dto.DevicePageQuery;
import com.water.monitor.entity.WmDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface DeviceMapper extends BaseMapper<WmDevice> {

    @Select({"<script>",
            "SELECT id, device_code AS code, device_name AS name, device_type AS type, area_name AS area, ",
            "install_address AS address, status, create_time AS createTime ",
            "FROM wm_device ",
            "<where>",
            "<if test='q.name != null and q.name != \"\"'> AND device_name LIKE CONCAT('%', #{q.name}, '%') </if>",
            "<if test='q.type != null and q.type != \"\"'> AND device_type = #{q.type} </if>",
            "<if test='q.area != null and q.area != \"\"'> AND area_name LIKE CONCAT('%', #{q.area}, '%') </if>",
            "<if test='q.status != null and q.status != \"\"'> AND status = #{q.status} </if>",
            "</where>",
            "ORDER BY id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectDevicePage(Page<Map<String, Object>> page, @Param("q") DevicePageQuery q);
}
