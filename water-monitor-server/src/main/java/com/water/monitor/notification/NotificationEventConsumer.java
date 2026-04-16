package com.water.monitor.notification;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.water.monitor.entity.WmNotification;
import com.water.monitor.notification.dto.NotifyEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class NotificationEventConsumer {

    private final NotificationMapper notificationMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    public NotificationEventConsumer(NotificationMapper notificationMapper,
                                     StringRedisTemplate stringRedisTemplate,
                                     NotificationWebSocketHandler notificationWebSocketHandler) {
        this.notificationMapper = notificationMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
    }

    @RabbitListener(queues = "${app.notify.queue}")
    public void onNotifyEvent(NotifyEvent event) {
        if (event == null || event.getUsername() == null || event.getUsername().isBlank()) {
            return;
        }
        String eventId = event.getEventId();
        if (eventId == null || eventId.isBlank()) {
            return;
        }

        String dedupKey = NotificationCacheKey.dedupKey(eventId);
        Boolean accepted = stringRedisTemplate.opsForValue()
                .setIfAbsent(dedupKey, "1", Duration.ofHours(24));
        if (!Boolean.TRUE.equals(accepted)) {
            return;
        }

        try {
            WmNotification row = new WmNotification();
            row.setUsername(event.getUsername());
            row.setNoticeType(event.getNoticeType());
            row.setTitle(event.getTitle());
            row.setContent(event.getContent());
            row.setBizType(event.getBizType());
            row.setBizId(event.getBizId());
            row.setReadFlag(0);
            row.setCreateTime(event.getEventTime() == null ? LocalDateTime.now() : event.getEventTime());
            notificationMapper.insert(row);

            Long unread = stringRedisTemplate.opsForValue()
                    .increment(NotificationCacheKey.unreadKey(event.getUsername()));
            long unreadCount = unread == null ? queryUnreadFromDb(event.getUsername()) : unread;
            if (unread == null) {
                stringRedisTemplate.opsForValue()
                        .set(NotificationCacheKey.unreadKey(event.getUsername()), String.valueOf(unreadCount));
            }

            notificationWebSocketHandler.pushNewNotice(event.getUsername(), toMap(row));
            notificationWebSocketHandler.pushUnreadCount(event.getUsername(), unreadCount);
        } catch (Exception ex) {
            stringRedisTemplate.delete(dedupKey);
            throw ex;
        }
    }

    private long queryUnreadFromDb(String username) {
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
