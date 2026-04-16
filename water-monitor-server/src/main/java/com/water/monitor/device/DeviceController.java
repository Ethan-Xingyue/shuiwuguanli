package com.water.monitor.device;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.device.dto.DevicePageQuery;
import com.water.monitor.device.dto.DeviceSaveRequest;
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
@RequestMapping("/api/device")
public class DeviceController {

    private final DeviceService deviceService;
    private final OperationLogService operationLogService;

    public DeviceController(DeviceService deviceService, OperationLogService operationLogService) {
        this.deviceService = deviceService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(DevicePageQuery query) {
        return Result.success(deviceService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(deviceService.detail(id));
    }

    @PostMapping("/add")
    public Result<Long> add(@Valid @RequestBody DeviceSaveRequest request, HttpServletRequest servletRequest) {
        Long id = deviceService.add(request);
        operationLogService.save(currentUser(servletRequest), "新增设备", "新增设备 " + request.getCode() + " " + request.getName());
        return Result.success("新增成功", id);
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody DeviceSaveRequest request, HttpServletRequest servletRequest) {
        deviceService.update(request);
        operationLogService.save(currentUser(servletRequest), "编辑设备", "编辑设备 " + request.getCode() + " " + request.getName());
        return Result.success("编辑成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        deviceService.delete(id);
        operationLogService.save(currentUser(servletRequest), "删除设备", "删除设备 ID " + id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/options")
    public Result<Object> options() {
        return Result.success(deviceService.options());
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
