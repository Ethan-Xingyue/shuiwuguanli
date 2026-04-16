package com.water.monitor.workorder;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.system.OperationLogService;
import com.water.monitor.workorder.dto.AssignRequest;
import com.water.monitor.workorder.dto.FinishRequest;
import com.water.monitor.workorder.dto.WorkOrderPageQuery;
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
@RequestMapping("/api/workorder")
public class WorkOrderController {

    private final WorkOrderService workOrderService;
    private final OperationLogService operationLogService;

    public WorkOrderController(WorkOrderService workOrderService, OperationLogService operationLogService) {
        this.workOrderService = workOrderService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(WorkOrderPageQuery query) {
        return Result.success(workOrderService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(workOrderService.detail(id));
    }

    @PostMapping("/assign/{id}")
    public Result<Void> assign(@PathVariable Long id,
                               @Valid @RequestBody AssignRequest body,
                               HttpServletRequest request) {
        workOrderService.assign(id, body);
        operationLogService.save(currentUser(request), "工单派单", "工单 " + id + " 派给用户 " + body.getAssigneeId());
        return Result.success("派单成功", null);
    }

    @PostMapping("/accept/{id}")
    public Result<Void> accept(@PathVariable Long id, HttpServletRequest request) {
        workOrderService.accept(id);
        operationLogService.save(currentUser(request), "工单接单", "工单 " + id + " 已接单");
        return Result.success("接单成功", null);
    }

    @PostMapping("/finish/{id}")
    public Result<Void> finish(@PathVariable Long id,
                               @Valid @RequestBody FinishRequest body,
                               HttpServletRequest request) {
        workOrderService.finish(id, body);
        operationLogService.save(currentUser(request), "完成工单", "工单 " + id + " 已完成");
        return Result.success("完成成功", null);
    }

    @PostMapping("/close/{id}")
    public Result<Void> close(@PathVariable Long id, HttpServletRequest request) {
        workOrderService.close(id);
        operationLogService.save(currentUser(request), "关闭工单", "工单 " + id + " 已关闭");
        return Result.success("关闭成功", null);
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
