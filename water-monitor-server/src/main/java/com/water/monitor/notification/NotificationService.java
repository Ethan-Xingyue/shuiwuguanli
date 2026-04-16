package com.water.monitor.notification;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.SysUser;
import com.water.monitor.entity.WmNotification;
import com.water.monitor.notification.dto.NotifyEvent;
import com.water.monitor.notification.dto.NotificationPageQuery;
import com.water.monitor.system.SysUserMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final SysUserMapper sysUserMapper;
    private final NotificationWebSocketHandler notificationWebSocketHandler;
    private final NotificationEventPublisher notificationEventPublisher;
    private final StringRedisTemplate stringRedisTemplate;

    public NotificationService(NotificationMapper notificationMapper,
                               SysUserMapper sysUserMapper,
                               NotificationWebSocketHandler notificationWebSocketHandler,
                               NotificationEventPublisher notificationEventPublisher,
                               StringRedisTemplate stringRedisTemplate) {
        this.notificationMapper = notificationMapper;
        this.sysUserMapper = sysUserMapper;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
        this.notificationEventPublisher = notificationEventPublisher;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public PageResult<Map<String, Object>> page(String username, NotificationPageQuery query) {
        Page<WmNotification> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<WmNotification> wrapper = new LambdaQueryWrapper<WmNotification>()
                .eq(WmNotification::getUsername, username)
                .orderByDesc(WmNotification::getId);
        if (query.getReadFlag() != null) {
            wrapper.eq(WmNotification::getReadFlag, query.getReadFlag());
        }
        if (query.getNoticeType() != null && !query.getNoticeType().isBlank()) {
            wrapper.eq(WmNotification::getNoticeType, query.getNoticeType().trim());
        }
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            String keyword = query.getKeyword().trim();
            wrapper.and(inner -> inner.like(WmNotification::getTitle, keyword)
                    .or()
                    .like(WmNotification::getContent, keyword));
        }
        IPage<WmNotification> result = notificationMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(this::toMap).toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public long unreadCount(String username) {
        if (username == null || username.isBlank()) {
            return 0L;
        }
        String key = NotificationCacheKey.unreadKey(username);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached != null && !cached.isBlank()) {
            try {
                return Long.parseLong(cached);
            } catch (NumberFormatException ignored) {
                // Fallback to DB query if cache value is malformed.
            }
        }
        long count = queryUnreadCount(username);
        stringRedisTemplate.opsForValue().set(key, String.valueOf(count));
        return count;
    }

    @Transactional(rollbackFor = Exception.class)
    public void markRead(String username, Long id) {
        WmNotification row = notificationMapper.selectById(id);
        if (row == null || !username.equals(row.getUsername())) {
            return;
        }
        if (row.getReadFlag() != null && row.getReadFlag() == 1) {
            return;
        }
        row.setReadFlag(1);
        notificationMapper.updateById(row);
        syncAndPushUnreadCount(username);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(String username) {
        WmNotification update = new WmNotification();
        update.setReadFlag(1);
        notificationMapper.update(update, new LambdaQueryWrapper<WmNotification>()
                .eq(WmNotification::getUsername, username)
                .eq(WmNotification::getReadFlag, 0));
        syncAndPushUnreadCount(username);
    }

    public void publishToEnabledUsers(String noticeType, String title, String content, String bizType, Long bizId) {
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, 1)
                .select(SysUser::getUsername));
        for (SysUser user : users) {
            if (user.getUsername() == null || user.getUsername().isBlank()) {
                continue;
            }
            publishToUser(user.getUsername(), noticeType, title, content, bizType, bizId);
        }
    }

    public void publishToUser(String username,
                              String noticeType,
                              String title,
                              String content,
                              String bizType,
                              Long bizId) {
        if (username == null || username.isBlank()) {
            return;
        }
        NotifyEvent event = new NotifyEvent();
        event.setEventId(UUID.randomUUID().toString().replace("-", ""));
        event.setUsername(username);
        event.setNoticeType(noticeType);
        event.setTitle(title);
        event.setContent(content);
        event.setBizType(bizType);
        event.setBizId(bizId);
        event.setEventTime(LocalDateTime.now());
        notificationEventPublisher.publish(event);
    }

    private void syncAndPushUnreadCount(String username) {
        long count = queryUnreadCount(username);
        stringRedisTemplate.opsForValue().set(NotificationCacheKey.unreadKey(username), String.valueOf(count));
        notificationWebSocketHandler.pushUnreadCount(username, count);
    }

    private long queryUnreadCount(String username) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<WmNotification>()
                .eq(WmNotification::getUsername, username)
                .eq(WmNotification::getReadFlag, 0));
    }

    private Map<String, Object> toMap(WmNotification row) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", row.getId());
        map.put("noticeType", row.getNoticeType());
        map.put("title", row.getTitle());
        map.put("content", row.getContent());
        map.put("bizType", row.getBizType());
        map.put("bizId", row.getBizId());
        map.put("readFlag", row.getReadFlag());
        map.put("createTime", row.getCreateTime());
        return map;
    }
}
