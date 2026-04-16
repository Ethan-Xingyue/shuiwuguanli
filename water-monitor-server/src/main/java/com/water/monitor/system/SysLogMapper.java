package com.water.monitor.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {

    @Select({"<script>",
            "SELECT username, operation_type AS type, operation_content AS content, operation_time AS time ",
            "FROM sys_log ",
            "<where>",
            "<if test='username != null and username != \"\"'> AND username LIKE CONCAT('%', #{username}, '%') </if>",
            "<if test='type != null and type != \"\"'> AND operation_type = #{type} </if>",
            "</where>",
            "ORDER BY id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectLogPage(Page<Map<String, Object>> page,
                                              @Param("username") String username,
                                              @Param("type") String type);
}
