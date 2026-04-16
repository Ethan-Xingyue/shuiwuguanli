package com.water.monitor.alarm.dto;

import lombok.Data;

@Data
public class AlarmPageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private String code;
    private String deviceName;
    private String alarmType;
    private String level;
    private String status;
}
