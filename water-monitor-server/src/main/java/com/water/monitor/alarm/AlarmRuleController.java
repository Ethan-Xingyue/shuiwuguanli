package com.water.monitor.alarm;

import com.water.monitor.alarm.dto.RulePageQuery;
import com.water.monitor.alarm.dto.RuleSaveRequest;
import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.system.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rule")
public class AlarmRuleController {

    private final AlarmRuleService alarmRuleService;
    private final OperationLogService operationLogService;

    public AlarmRuleController(AlarmRuleService alarmRuleService, OperationLogService operationLogService) {
        this.alarmRuleService = alarmRuleService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(RulePageQuery query) {
        return Result.success(alarmRuleService.page(query));
    }

    @PostMapping("/add")
    public Result<Long> add(@Valid @RequestBody RuleSaveRequest request, HttpServletRequest servletRequest) {
        Long id = alarmRuleService.add(request);
        operationLogService.save(currentUser(servletRequest), "新增规则", "新增规则 " + request.getName());
        return Result.success("新增成功", id);
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody RuleSaveRequest request, HttpServletRequest servletRequest) {
        alarmRuleService.update(request);
        operationLogService.save(currentUser(servletRequest), "编辑规则", "编辑规则 " + request.getName());
        return Result.success("编辑成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        alarmRuleService.delete(id);
        operationLogService.save(currentUser(servletRequest), "删除规则", "删除规则 ID " + id);
        return Result.success("删除成功", null);
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
