package com.water.monitor.system;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.system.dto.ChangePasswordRequest;
import com.water.monitor.system.dto.ResetPasswordRequest;
import com.water.monitor.system.dto.UserPageQuery;
import com.water.monitor.system.dto.UserSaveRequest;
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
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final OperationLogService operationLogService;

    public UserController(UserService userService, OperationLogService operationLogService) {
        this.userService = userService;
        this.operationLogService = operationLogService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(UserPageQuery query) {
        return Result.success(userService.page(query));
    }

    @GetMapping("/profile")
    public Result<Object> profile(HttpServletRequest request) {
        return Result.success(userService.profile(currentUser(request)));
    }

    @PostMapping("/add")
    public Result<Long> add(@Valid @RequestBody UserSaveRequest request, HttpServletRequest servletRequest) {
        Long id = userService.add(request);
        operationLogService.save(currentUser(servletRequest), "新增用户", "新增用户 " + request.getUsername());
        return Result.success("新增成功", id);
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody UserSaveRequest request, HttpServletRequest servletRequest) {
        userService.update(request);
        operationLogService.save(currentUser(servletRequest), "编辑用户", "编辑用户 " + request.getUsername());
        return Result.success("编辑成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        userService.delete(id);
        operationLogService.save(currentUser(servletRequest), "删除用户", "删除用户ID " + id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest servletRequest) {
        userService.resetPassword(request);
        operationLogService.save(currentUser(servletRequest), "重置密码", "重置用户密码 ID " + request.getId());
        return Result.success("重置成功", null);
    }

    @PostMapping("/changePassword")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request, HttpServletRequest servletRequest) {
        userService.changePassword(currentUser(servletRequest), request);
        operationLogService.save(currentUser(servletRequest), "修改密码", "修改个人密码");
        return Result.success("修改成功", null);
    }

    @GetMapping("/roleOptions")
    public Result<Object> roleOptions() {
        return Result.success(userService.roleOptions());
    }

    @GetMapping("/options")
    public Result<Object> userOptions() {
        return Result.success(userService.userOptions());
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
