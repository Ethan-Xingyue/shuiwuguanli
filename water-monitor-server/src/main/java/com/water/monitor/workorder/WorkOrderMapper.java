package com.water.monitor.workorder;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.entity.WmWorkOrder;
import com.water.monitor.workorder.dto.WorkOrderPageQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface WorkOrderMapper extends BaseMapper<WmWorkOrder> {

    @Select({"<script>",
            "SELECT w.id, w.work_order_code AS code, w.title, a.alarm_code AS sourceAlarm, u.real_name AS assignee,",
            "CASE w.status WHEN 'pending' THEN '待处理' WHEN 'assigned' THEN '已派单' WHEN 'processing' THEN '处理中' WHEN 'finished' THEN '已完成' ELSE '已关闭' END AS status,",
            "w.create_time AS createTime, w.finish_time AS finishTime ",
            "FROM wm_work_order w ",
            "LEFT JOIN wm_alarm a ON w.source_alarm_id = a.id ",
            "LEFT JOIN sys_user u ON w.assignee_id = u.id ",
            "<where>",
            "<if test='q.code != null and q.code != \"\"'> AND w.work_order_code LIKE CONCAT('%', #{q.code}, '%') </if>",
            "<if test='q.title != null and q.title != \"\"'> AND w.title LIKE CONCAT('%', #{q.title}, '%') </if>",
            "<if test='q.assignee != null and q.assignee != \"\"'> AND u.real_name = #{q.assignee} </if>",
            "<if test='q.status != null and q.status != \"\"'>",
            "  AND w.status = CASE #{q.status} WHEN '待处理' THEN 'pending' WHEN '已派单' THEN 'assigned' WHEN '处理中' THEN 'processing' WHEN '已完成' THEN 'finished' ELSE 'closed' END",
            "</if>",
            "</where>",
            "ORDER BY w.id DESC",
            "</script>"})
    IPage<Map<String, Object>> selectWorkOrderPage(Page<Map<String, Object>> page, @Param("q") WorkOrderPageQuery q);

    @Select("SELECT id, work_order_code AS code, source_alarm_id AS sourceAlarmId, title, content, assignee_id AS assigneeId, status, handle_result AS handleResult, create_time AS createTime, finish_time AS finishTime FROM wm_work_order WHERE id = #{id}")
    Map<String, Object> selectWorkOrderDetail(@Param("id") Long id);
}
