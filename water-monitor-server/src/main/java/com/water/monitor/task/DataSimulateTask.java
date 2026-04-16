package com.water.monitor.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.water.monitor.alarm.AlarmService;
import com.water.monitor.entity.WmMonitorData;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.monitor.MonitorDataMapper;
import com.water.monitor.point.PointMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class DataSimulateTask {

    @Value("${task.simulate-enabled:false}")
    private boolean enabled;

    private final PointMapper pointMapper;
    private final MonitorDataMapper monitorDataMapper;
    private final AlarmService alarmService;

    public DataSimulateTask(PointMapper pointMapper, MonitorDataMapper monitorDataMapper, AlarmService alarmService) {
        this.pointMapper = pointMapper;
        this.monitorDataMapper = monitorDataMapper;
        this.alarmService = alarmService;
    }

    @Scheduled(fixedDelayString = "${task.simulate-delay-ms:5000}")
    public void simulateData() {
        if (!enabled) {
            return;
        }
        List<WmPoint> points = pointMapper.selectList(new LambdaQueryWrapper<WmPoint>()
                .eq(WmPoint::getEnabled, 1));
        LocalDateTime now = LocalDateTime.now();
        for (WmPoint point : points) {
            double value = randomValue(point);
            WmMonitorData data = new WmMonitorData();
            data.setDeviceId(point.getDeviceId());
            data.setPointId(point.getId());
            data.setCollectTime(now);
            data.setMetricValue(value);
            data.setCreateTime(now);
            data.setDataStatus((point.getUpperLimit() != null && value > point.getUpperLimit())
                    || (point.getLowerLimit() != null && value < point.getLowerLimit())
                    ? "abnormal"
                    : "normal");
            monitorDataMapper.insert(data);
            alarmService.detect(data, point);
        }
    }

    private double randomValue(WmPoint point) {
        double upper = point.getUpperLimit() == null ? 100D : point.getUpperLimit();
        double lower = point.getLowerLimit() == null ? 0D : point.getLowerLimit();
        double mid = (upper + lower) / 2;
        double jitter = (upper - lower) * 0.25;
        return Math.round((mid + ThreadLocalRandom.current().nextDouble(-jitter, jitter)) * 100.0) / 100.0;
    }
}
