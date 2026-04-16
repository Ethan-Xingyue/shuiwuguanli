package com.water.monitor.monitor.dto;

import org.springframework.format.annotation.DateTimeFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HistoryQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private Long deviceId;
    private Long pointId;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
