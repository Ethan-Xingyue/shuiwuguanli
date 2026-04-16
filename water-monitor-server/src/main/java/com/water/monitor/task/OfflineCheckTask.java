package com.water.monitor.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.water.monitor.alarm.AlarmService;
import com.water.monitor.alarm.AlarmRuleService;
import com.water.monitor.entity.WmDevice;
import com.water.monitor.entity.WmMonitorData;
import com.water.monitor.monitor.MonitorDataMapper;
import com.water.monitor.device.DeviceMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OfflineCheckTask {

    @Value("${task.offline-check-enabled:false}")
    private boolean enabled;

    @Value("${task.offline-minutes:10}")
    private long offlineMinutes;

    private final DeviceMapper deviceMapper;
    private final MonitorDataMapper monitorDataMapper;
    private final AlarmService alarmService;
    private final AlarmRuleService alarmRuleService;

    public OfflineCheckTask(DeviceMapper deviceMapper,
                            MonitorDataMapper monitorDataMapper,
                            AlarmService alarmService,
                            AlarmRuleService alarmRuleService) {
        this.deviceMapper = deviceMapper;
        this.monitorDataMapper = monitorDataMapper;
        this.alarmService = alarmService;
        this.alarmRuleService = alarmRuleService;
    }

    @Scheduled(fixedDelayString = "${task.offline-check-delay-ms:60000}")
    public void checkOffline() {
        if (!enabled) {
            return;
        }
        List<WmDevice> devices = deviceMapper.selectList(new LambdaQueryWrapper<WmDevice>()
                .eq(WmDevice::getStatus, "online"));
        LocalDateTime now = LocalDateTime.now();
        long thresholdMinutes = resolveOfflineMinutes();
        for (WmDevice device : devices) {
            WmMonitorData latest = monitorDataMapper.selectOne(new LambdaQueryWrapper<WmMonitorData>()
                    .eq(WmMonitorData::getDeviceId, device.getId())
                    .orderByDesc(WmMonitorData::getCollectTime)
                    .last("LIMIT 1"));
            if (latest == null || Duration.between(latest.getCollectTime(), now).toMinutes() >= thresholdMinutes) {
                alarmService.createOfflineAlarm(device.getId(), "设备离线超过 " + thresholdMinutes + " 分钟");
            }
        }
    }

    private long resolveOfflineMinutes() {
        com.water.monitor.entity.WmAlarmRule rule = alarmRuleService.findEnabledByType("offline", "全部");
        if (rule != null && rule.getThresholdValue() != null) {
            return Math.max(1L, Math.round(rule.getThresholdValue()));
        }
        return offlineMinutes;
    }
}
