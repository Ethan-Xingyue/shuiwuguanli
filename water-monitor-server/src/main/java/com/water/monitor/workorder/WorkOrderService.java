package com.water.monitor.workorder;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.SysUser;
import com.water.monitor.entity.WmAlarm;
import com.water.monitor.entity.WmWorkOrder;
import com.water.monitor.notification.NotificationService;
import com.water.monitor.system.SysUserMapper;
import com.water.monitor.workorder.dto.AssignRequest;
import com.water.monitor.workorder.dto.FinishRequest;
import com.water.monitor.workorder.dto.WorkOrderPageQuery;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class WorkOrderService {

    private final WorkOrderMapper workOrderMapper;
    private final SysUserMapper sysUserMapper;
    private final com.water.monitor.alarm.AlarmMapper alarmMapper;
    private final NotificationService notificationService;

    public WorkOrderService(WorkOrderMapper workOrderMapper,
                            SysUserMapper sysUserMapper,
                            com.water.monitor.alarm.AlarmMapper alarmMapper,
                            NotificationService notificationService) {
        this.workOrderMapper = workOrderMapper;
        this.sysUserMapper = sysUserMapper;
        this.alarmMapper = alarmMapper;
        this.notificationService = notificationService;
    }

    public PageResult<Map<String, Object>> page(WorkOrderPageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = workOrderMapper.selectWorkOrderPage(page, query);
        return PageResult.from(result);
    }

    public Map<String, Object> detail(Long id) {
        Map<String, Object> detail = workOrderMapper.selectWorkOrderDetail(id);
        if (detail == null) {
            throw new ApiException("工单不存在");
        }
        return detail;
    }

    public void assign(Long id, AssignRequest request) {
        WmWorkOrder order = requireOrder(id);
        SysUser user = sysUserMapper.selectById(request.getAssigneeId());
        if (user == null || user.getStatus() == null || user.getStatus() == 0) {
            throw new ApiException("处理人不存在或已禁用");
        }
        order.setAssigneeId(request.getAssigneeId());
        order.setStatus("assigned");
        workOrderMapper.updateById(order);
        updateAlarmStatus(order.getSourceAlarmId(), "processing", false);
        notificationService.publishToUser(user.getUsername(),
                "workorder",
                "工单待处理",
                "工单 " + order.getWorkOrderCode() + " 已指派给你",
                "workorder",
                order.getId());
    }

    public void accept(Long id) {
        WmWorkOrder order = requireOrder(id);
        if (!"assigned".equals(order.getStatus()) && !"pending".equals(order.getStatus())) {
            throw new ApiException("当前状态不可接单");
        }
        order.setStatus("processing");
        workOrderMapper.updateById(order);
        updateAlarmStatus(order.getSourceAlarmId(), "processing", false);
        notificationService.publishToEnabledUsers(
                "workorder",
                "工单已接单",
                "工单 " + order.getWorkOrderCode() + " 已进入处理中",
                "workorder",
                order.getId());
    }

    public void finish(Long id, FinishRequest request) {
        WmWorkOrder order = requireOrder(id);
        order.setStatus("finished");
        order.setHandleResult(request.getHandleResult());
        order.setFinishTime(LocalDateTime.now());
        workOrderMapper.updateById(order);
        updateAlarmStatus(order.getSourceAlarmId(), "confirmed", false);
        notificationService.publishToEnabledUsers(
                "workorder",
                "工单已完成",
                "工单 " + order.getWorkOrderCode() + " 已完成",
                "workorder",
                order.getId());
    }

    public void close(Long id) {
        WmWorkOrder order = requireOrder(id);
        order.setStatus("closed");
        if (order.getFinishTime() == null) {
            order.setFinishTime(LocalDateTime.now());
        }
        workOrderMapper.updateById(order);
        updateAlarmStatus(order.getSourceAlarmId(), "closed", true);
        notificationService.publishToEnabledUsers(
                "workorder",
                "工单已关闭",
                "工单 " + order.getWorkOrderCode() + " 已关闭",
                "workorder",
                order.getId());
    }

    private WmWorkOrder requireOrder(Long id) {
        WmWorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new ApiException("工单不存在");
        }
        return order;
    }

    private void updateAlarmStatus(Long alarmId, String status, boolean closeTime) {
        if (alarmId == null) {
            return;
        }
        WmAlarm alarm = alarmMapper.selectById(alarmId);
        if (alarm == null) {
            return;
        }
        alarm.setAlarmStatus(status);
        if (closeTime) {
            alarm.setCloseTime(LocalDateTime.now());
        }
        alarmMapper.updateById(alarm);
    }
}
