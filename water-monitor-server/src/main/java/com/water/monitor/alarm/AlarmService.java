package com.water.monitor.alarm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.alarm.dto.AlarmPageQuery;
import com.water.monitor.alarm.dto.ToWorkOrderRequest;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.CodeGenerator;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.SysUser;
import com.water.monitor.entity.WmAlarm;
import com.water.monitor.entity.WmMonitorData;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.entity.WmWorkOrder;
import com.water.monitor.monitor.MonitorDataMapper;
import com.water.monitor.notification.NotificationService;
import com.water.monitor.system.SysUserMapper;
import com.water.monitor.workorder.WorkOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AlarmService {

    private final AlarmMapper alarmMapper;
    private final WorkOrderMapper workOrderMapper;
    private final SysUserMapper sysUserMapper;
    private final AlarmRuleService alarmRuleService;
    private final MonitorDataMapper monitorDataMapper;
    private final NotificationService notificationService;

    public AlarmService(AlarmMapper alarmMapper,
                        WorkOrderMapper workOrderMapper,
                        SysUserMapper sysUserMapper,
                        AlarmRuleService alarmRuleService,
                        MonitorDataMapper monitorDataMapper,
                        NotificationService notificationService) {
        this.alarmMapper = alarmMapper;
        this.workOrderMapper = workOrderMapper;
        this.sysUserMapper = sysUserMapper;
        this.alarmRuleService = alarmRuleService;
        this.monitorDataMapper = monitorDataMapper;
        this.notificationService = notificationService;
    }

    public PageResult<Map<String, Object>> page(AlarmPageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = alarmMapper.selectAlarmPage(page, query);
        return PageResult.from(result);
    }

    public Map<String, Object> detail(Long id) {
        Map<String, Object> detail = alarmMapper.selectAlarmDetail(id);
        if (detail == null) {
            throw new ApiException("告警不存在");
        }
        return detail;
    }

    public void confirm(Long id) {
        WmAlarm alarm = requireAlarm(id);
        if ("closed".equals(alarm.getAlarmStatus())) {
            throw new ApiException("已关闭告警不能确认");
        }
        alarm.setAlarmStatus("confirmed");
        alarmMapper.updateById(alarm);
    }

    public void close(Long id) {
        WmAlarm alarm = requireAlarm(id);
        alarm.setAlarmStatus("closed");
        alarm.setCloseTime(LocalDateTime.now());
        alarmMapper.updateById(alarm);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long toWorkOrder(Long alarmId, ToWorkOrderRequest request) {
        WmAlarm alarm = requireAlarm(alarmId);
        if ("closed".equals(alarm.getAlarmStatus())) {
            throw new ApiException("已关闭告警不能转工单");
        }

        SysUser assignee = sysUserMapper.selectById(request.getAssigneeId());
        if (assignee == null || assignee.getStatus() == null || assignee.getStatus() == 0) {
            throw new ApiException("处理人不存在或已禁用");
        }

        WmWorkOrder existing = workOrderMapper.selectOne(new LambdaQueryWrapper<WmWorkOrder>()
                .eq(WmWorkOrder::getSourceAlarmId, alarmId)
                .in(WmWorkOrder::getStatus, "pending", "assigned", "processing")
                .last("LIMIT 1"));
        if (existing != null) {
            return existing.getId();
        }

        WmWorkOrder workOrder = new WmWorkOrder();
        workOrder.setWorkOrderCode(CodeGenerator.next("W"));
        workOrder.setSourceAlarmId(alarmId);
        workOrder.setTitle(request.getTitle());
        workOrder.setContent(request.getContent());
        workOrder.setAssigneeId(request.getAssigneeId());
        workOrder.setStatus("assigned");
        workOrder.setCreateTime(LocalDateTime.now());
        workOrderMapper.insert(workOrder);

        alarm.setAlarmStatus("processing");
        alarmMapper.updateById(alarm);

        notificationService.publishToUser(assignee.getUsername(),
                "workorder",
                "新工单已分配",
                "工单 " + workOrder.getWorkOrderCode() + " 已分配给你，请及时处理",
                "workorder",
                workOrder.getId());
        return workOrder.getId();
    }

    public void detect(WmMonitorData data, WmPoint point) {
        detectThreshold(data, point);
        detectMutation(data, point);
        detectFreeze(data, point);
    }

    private void detectThreshold(WmMonitorData data, WmPoint point) {
        if (data.getMetricValue() == null || point == null) {
            return;
        }
        if (point.getUpperLimit() != null && data.getMetricValue() > point.getUpperLimit()) {
            createIfNotExists(point.getDeviceId(), point.getId(), "越上限", "high",
                    point.getPointName() + "超上限，当前值 " + data.getMetricValue() + " " + point.getUnit(),
                    data.getCollectTime());
            return;
        }
        if (point.getLowerLimit() != null && data.getMetricValue() < point.getLowerLimit()) {
            createIfNotExists(point.getDeviceId(), point.getId(), "低于下限", "high",
                    point.getPointName() + "低于下限，当前值 " + data.getMetricValue() + " " + point.getUnit(),
                    data.getCollectTime());
        }
    }

    private void detectMutation(WmMonitorData data, WmPoint point) {
        if (data.getMetricValue() == null || point == null) {
            return;
        }
        double threshold = resolveThreshold("mutation", point.getMetricType(), 25D);
        List<WmMonitorData> rows = monitorDataMapper.selectList(new LambdaQueryWrapper<WmMonitorData>()
                .eq(WmMonitorData::getPointId, point.getId())
                .orderByDesc(WmMonitorData::getCollectTime)
                .orderByDesc(WmMonitorData::getId)
                .last("LIMIT 2"));
        if (rows.size() < 2 || rows.get(1).getMetricValue() == null) {
            return;
        }
        double diff = Math.abs(rows.get(0).getMetricValue() - rows.get(1).getMetricValue());
        if (diff > threshold) {
            createIfNotExists(point.getDeviceId(), point.getId(), "突变", "medium",
                    "数值突变，变化量 " + format(diff) + " " + safeUnit(point.getUnit()),
                    data.getCollectTime());
        }
    }

    private void detectFreeze(WmMonitorData data, WmPoint point) {
        if (data.getMetricValue() == null || point == null) {
            return;
        }
        int freezeCount = (int) Math.round(resolveThreshold("freeze", point.getMetricType(), 5D));
        if (freezeCount <= 1) {
            freezeCount = 5;
        }
        List<WmMonitorData> rows = monitorDataMapper.selectList(new LambdaQueryWrapper<WmMonitorData>()
                .eq(WmMonitorData::getPointId, point.getId())
                .orderByDesc(WmMonitorData::getCollectTime)
                .orderByDesc(WmMonitorData::getId)
                .last("LIMIT " + freezeCount));
        if (rows.size() < freezeCount) {
            return;
        }
        Double first = rows.get(0).getMetricValue();
        if (first == null) {
            return;
        }
        for (WmMonitorData row : rows) {
            if (row.getMetricValue() == null || Double.compare(row.getMetricValue(), first) != 0) {
                return;
            }
        }
        createIfNotExists(point.getDeviceId(), point.getId(), "冻结", "medium",
                "数据冻结，连续 " + freezeCount + " 条相同",
                data.getCollectTime());
    }

    public void createOfflineAlarm(Long deviceId, String content) {
        WmAlarm existing = alarmMapper.selectOne(new LambdaQueryWrapper<WmAlarm>()
                .eq(WmAlarm::getDeviceId, deviceId)
                .isNull(WmAlarm::getPointId)
                .eq(WmAlarm::getAlarmType, "离线")
                .ne(WmAlarm::getAlarmStatus, "closed")
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        WmAlarm alarm = new WmAlarm();
        alarm.setAlarmCode(CodeGenerator.next("A"));
        alarm.setDeviceId(deviceId);
        alarm.setPointId(null);
        alarm.setAlarmType("离线");
        alarm.setAlarmLevel("high");
        alarm.setAlarmContent(content);
        alarm.setAlarmStatus("pending");
        alarm.setAlarmTime(LocalDateTime.now());
        alarmMapper.insert(alarm);
        notificationService.publishToEnabledUsers(
                "alarm",
                "设备离线告警",
                content,
                "alarm",
                alarm.getId());
    }

    private double resolveThreshold(String ruleType, String metricType, double defaultValue) {
        com.water.monitor.entity.WmAlarmRule rule = alarmRuleService.findEnabledByType(ruleType, metricType);
        if (rule == null || rule.getThresholdValue() == null) {
            return defaultValue;
        }
        return rule.getThresholdValue();
    }

    private String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private String safeUnit(String unit) {
        return unit == null ? "" : unit;
    }

    private void createIfNotExists(Long deviceId,
                                   Long pointId,
                                   String alarmType,
                                   String level,
                                   String content,
                                   LocalDateTime alarmTime) {
        WmAlarm existing = alarmMapper.selectOne(new LambdaQueryWrapper<WmAlarm>()
                .eq(WmAlarm::getPointId, pointId)
                .eq(WmAlarm::getAlarmType, alarmType)
                .ne(WmAlarm::getAlarmStatus, "closed")
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        WmAlarm alarm = new WmAlarm();
        alarm.setAlarmCode(CodeGenerator.next("A"));
        alarm.setDeviceId(deviceId);
        alarm.setPointId(pointId);
        alarm.setAlarmType(alarmType);
        alarm.setAlarmLevel(level);
        alarm.setAlarmContent(content);
        alarm.setAlarmStatus("pending");
        alarm.setAlarmTime(alarmTime == null ? LocalDateTime.now() : alarmTime);
        alarmMapper.insert(alarm);
        notificationService.publishToEnabledUsers(
                "alarm",
                "新告警: " + alarmType,
                content,
                "alarm",
                alarm.getId());
    }

    private WmAlarm requireAlarm(Long id) {
        WmAlarm alarm = alarmMapper.selectById(id);
        if (alarm == null) {
            throw new ApiException("告警不存在");
        }
        return alarm;
    }
}
