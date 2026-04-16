package com.water.monitor.notification;

import com.water.monitor.common.PageResult;
import com.water.monitor.common.Result;
import com.water.monitor.notification.dto.NotificationPageQuery;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(NotificationPageQuery query, HttpServletRequest request) {
        return Result.success(notificationService.page(currentUser(request), query));
    }

    @GetMapping("/unreadCount")
    public Result<Map<String, Object>> unreadCount(HttpServletRequest request) {
        long count = notificationService.unreadCount(currentUser(request));
        return Result.success(Map.of("count", count));
    }

    @PostMapping("/read/{id}")
    public Result<Void> markRead(@PathVariable Long id, HttpServletRequest request) {
        notificationService.markRead(currentUser(request), id);
        return Result.success("已标记已读", null);
    }

    @PostMapping("/readAll")
    public Result<Void> markAllRead(HttpServletRequest request) {
        notificationService.markAllRead(currentUser(request));
        return Result.success("已全部标记已读", null);
    }

    private String currentUser(HttpServletRequest request) {
        Object username = request.getAttribute("username");
        return username == null ? "system" : username.toString();
    }
}
