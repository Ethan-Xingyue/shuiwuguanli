package com.water.monitor.notification.dto;

import lombok.Data;

@Data
public class NotificationPageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private Integer readFlag;
    private String noticeType;
    private String keyword;
}
