package com.water.monitor.alarm;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.alarm.dto.RulePageQuery;
import com.water.monitor.entity.WmAlarmRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface AlarmRuleMapper extends BaseMapper<WmAlarmRule> {

    @Select({"<script>",
            "SELECT id, rule_name AS name, rule_type AS type, metric_type AS metric, threshold_value AS threshold, enabled, remark ",
            "FROM wm_alarm_rule ",
            "<where>",
            "<if test='q.name != null and q.name != \"\"'> AND rule_name LIKE CONCAT('%', #{q.name}, '%') </if>",
            "<if test='q.type != null and q.type != \"\"'> AND rule_type = #{q.type} </if>",
            "<if test='q.metric != null and q.metric != \"\"'> AND metric_type = #{q.metric} </if>",
            "<if test='q.enabled != null'> AND enabled = #{q.enabled} </if>",
            "</where>",
            "ORDER BY id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectRulePage(Page<Map<String, Object>> page, @Param("q") RulePageQuery query);
}
