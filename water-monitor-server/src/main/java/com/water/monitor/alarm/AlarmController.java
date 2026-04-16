package com.water.monitor.alarm;

import com.water.monitor.alarm.dto.AlarmPageQuery;
import com.water.monitor.alarm.dto.ToWorkOrderRequest;
import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.system.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/alarm")
public class AlarmController {

    private final AlarmService alarmService;
    private final OperationLogService operationLogService;

    public AlarmController(AlarmService alarmService, OperationLogService operationLogService) {
        this.alarmService = alarmService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(AlarmPageQuery query) {
        return Result.success(alarmService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(alarmService.detail(id));
    }

    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id, HttpServletRequest request) {
        alarmService.confirm(id);
        operationLogService.save(currentUser(request), "确认告警", "确认告警 ID " + id);
        return Result.success("确认成功", null);
    }

    @PostMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id, HttpServletRequest request) {
        alarmService.close(id);
        operationLogService.save(currentUser(request), "关闭告警", "关闭告警 ID " + id);
        return Result.success("关闭成功", null);
    }

    @PostMapping("/toWorkOrder/{id}")
    public Result<Long> toWorkOrder(@PathVariable Long id,
                                    @Valid @RequestBody ToWorkOrderRequest body,
                                    HttpServletRequest request) {
        Long workOrderId = alarmService.toWorkOrder(id, body);
        operationLogService.save(currentUser(request), "告警转工单", "告警 " + id + " 转工单 " + workOrderId);
        return Result.success("转工单成功", workOrderId);
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
