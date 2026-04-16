package com.water.monitor.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.entity.SysUser;
import com.water.monitor.system.dto.UserPageQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select({"<script>",
            "SELECT u.id, u.username, u.real_name AS name, r.role_name AS role, u.status, u.create_time AS createTime ",
            "FROM sys_user u LEFT JOIN sys_role r ON u.role_id = r.id ",
            "<where>",
            "<if test='q.username != null and q.username != \"\"'> AND u.username LIKE CONCAT('%', #{q.username}, '%') </if>",
            "<if test='q.name != null and q.name != \"\"'> AND u.real_name LIKE CONCAT('%', #{q.name}, '%') </if>",
            "<if test='q.role != null and q.role != \"\"'> AND r.role_name = #{q.role} </if>",
            "<if test='q.status != null and q.status != \"\"'> AND (CASE WHEN u.status = 1 THEN '启用' ELSE '禁用' END) = #{q.status} </if>",
            "</where>",
            "ORDER BY u.id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectUserPage(Page<Map<String, Object>> page, @Param("q") UserPageQuery q);
}
