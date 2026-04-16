package com.water.monitor.point;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.point.dto.PointPageQuery;
import com.water.monitor.point.dto.PointSaveRequest;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/point")
public class PointController {

    private final PointService pointService;
    private final OperationLogService operationLogService;

    public PointController(PointService pointService, OperationLogService operationLogService) {
        this.pointService = pointService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(PointPageQuery query) {
        return Result.success(pointService.page(query));
    }

    @PostMapping("/add")
    public Result<Long> add(@Valid @RequestBody PointSaveRequest request, HttpServletRequest servletRequest) {
        Long id = pointService.add(request);
        operationLogService.save(currentUser(servletRequest), "新增测点", "新增测点 " + request.getCode() + " " + request.getName());
        return Result.success("新增成功", id);
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody PointSaveRequest request, HttpServletRequest servletRequest) {
        pointService.update(request);
        operationLogService.save(currentUser(servletRequest), "编辑测点", "编辑测点 " + request.getCode() + " " + request.getName());
        return Result.success("编辑成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        pointService.delete(id);
        operationLogService.save(currentUser(servletRequest), "删除测点", "删除测点 ID " + id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/deviceOptions")
    public Result<Object> deviceOptions() {
        return Result.success(pointService.deviceOptions());
    }

    @GetMapping("/options")
    public Result<Object> pointOptions(@RequestParam(required = false) Long deviceId) {
        return Result.success(pointService.pointOptions(deviceId));
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
