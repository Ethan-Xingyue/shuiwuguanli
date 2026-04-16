package com.water.monitor.monitor;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.monitor.dto.HistoryQuery;
import com.water.monitor.monitor.dto.MonitorImportResponse;
import com.water.monitor.monitor.dto.RealtimeQuery;
import com.water.monitor.system.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    private final MonitorService monitorService;
    private final OperationLogService operationLogService;

    public MonitorController(MonitorService monitorService, OperationLogService operationLogService) {
        this.monitorService = monitorService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/realtime")
    public Result<Map<String, Object>> realtime(RealtimeQuery query) {
        return Result.success(monitorService.realtime(query));
    }

    @GetMapping("/history")
    public Result<PageResult<Map<String, Object>>> history(HistoryQuery query) {
        return Result.success(monitorService.history(query));
    }

    @PostMapping("/import")
    public Result<MonitorImportResponse> importCsv(@RequestParam("file") MultipartFile file,
                                                   HttpServletRequest request) {
        MonitorImportResponse response = monitorService.importCsv(file);
        operationLogService.save(currentUser(request), "导入监测数据",
                "导入监测数据: 成功 " + response.getSuccess() + " 条, 失败 " + response.getFailed() + " 条");
        return Result.success("导入完成", response);
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
