package com.water.monitor.notification.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotifyEvent {

    private String eventId;
    private String username;
    private String noticeType;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private LocalDateTime eventTime;
}
