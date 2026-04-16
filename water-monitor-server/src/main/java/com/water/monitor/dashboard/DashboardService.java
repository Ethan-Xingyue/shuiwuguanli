package com.water.monitor.dashboard;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.water.monitor.alarm.AlarmMapper;
import com.water.monitor.alarm.dto.AlarmPageQuery;
import com.water.monitor.entity.WmDevice;
import com.water.monitor.device.DeviceMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DashboardMapper dashboardMapper;
    private final DeviceMapper deviceMapper;
    private final AlarmMapper alarmMapper;

    public DashboardService(DashboardMapper dashboardMapper, DeviceMapper deviceMapper, AlarmMapper alarmMapper) {
        this.dashboardMapper = dashboardMapper;
        this.deviceMapper = deviceMapper;
        this.alarmMapper = alarmMapper;
    }

    public Map<String, Object> summary() {
        Long deviceTotal = dashboardMapper.countDevices();
        Long online = dashboardMapper.countOnlineDevices();
        Long offline = dashboardMapper.countOfflineDevices();
        Long todayAlarm = dashboardMapper.countTodayAlarms();
        Long pending = dashboardMapper.countPendingWorkOrders();

        Map<String, Object> summary = new HashMap<>();
        summary.put("deviceTotal", deviceTotal);
        summary.put("onlineDevices", online);
        summary.put("offlineDevices", offline);
        summary.put("todayAlarms", todayAlarm);
        summary.put("pendingWorkOrders", pending);
        return summary;
    }

    public List<Map<String, Object>> alarmTrend() {
        return dashboardMapper.alarmTrend();
    }

    public List<Map<String, Object>> workOrderStats() {
        return dashboardMapper.workOrderStats();
    }

    public List<Map<String, Object>> deviceStats() {
        Long online = dashboardMapper.countOnlineDevices();
        Long offline = dashboardMapper.countOfflineDevices();
        Long fault = deviceMapper.selectCount(new LambdaQueryWrapper<WmDevice>().eq(WmDevice::getStatus, "fault"));
        return List.of(
                statItem("在线", online),
                statItem("离线", offline),
                statItem("故障", fault)
        );
    }

    public List<Map<String, Object>> alarmTypeStats() {
        return dashboardMapper.alarmTypeStats();
    }

    public List<Map<String, Object>> areaOnlineRate() {
        return dashboardMapper.areaOnlineRate();
    }

    public List<Map<String, Object>> latestAlarms() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 5);
        AlarmPageQuery query = new AlarmPageQuery();
        return alarmMapper.selectAlarmPage(page, query).getRecords();
    }

    private Map<String, Object> statItem(String name, Long value) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("value", value == null ? 0 : value);
        return item;
    }
}
