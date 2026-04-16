package com.water.monitor.system;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/system/log")
public class SystemLogController {

    private final UserService userService;

    public SystemLogController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(@RequestParam(defaultValue = "1") long pageNum,
                                                        @RequestParam(defaultValue = "10") long pageSize,
                                                        @RequestParam(required = false) String username,
                                                        @RequestParam(required = false) String type) {
        return Result.success(userService.logPage(pageNum, pageSize, username, type));
    }
}
