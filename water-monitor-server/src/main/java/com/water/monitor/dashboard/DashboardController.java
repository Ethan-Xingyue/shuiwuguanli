package com.water.monitor.dashboard;

import com.water.monitor.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public Result<Object> summary() {
        return Result.success(dashboardService.summary());
    }

    @GetMapping("/alarmTrend")
    public Result<Object> alarmTrend() {
        return Result.success(dashboardService.alarmTrend());
    }

    @GetMapping("/workOrderStats")
    public Result<Object> workOrderStats() {
        return Result.success(dashboardService.workOrderStats());
    }

    @GetMapping("/deviceStats")
    public Result<Object> deviceStats() {
        return Result.success(dashboardService.deviceStats());
    }

    @GetMapping("/alarmTypeStats")
    public Result<Object> alarmTypeStats() {
        return Result.success(dashboardService.alarmTypeStats());
    }

    @GetMapping("/areaOnlineRate")
    public Result<Object> areaOnlineRate() {
        return Result.success(dashboardService.areaOnlineRate());
    }

    @GetMapping("/latestAlarms")
    public Result<Object> latestAlarms() {
        return Result.success(dashboardService.latestAlarms());
    }
}
