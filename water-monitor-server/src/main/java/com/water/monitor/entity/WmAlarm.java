package com.water.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wm_alarm")
public class WmAlarm {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String alarmCode;
    private Long deviceId;
    private Long pointId;
    private String alarmType;
    private String alarmLevel;
    private String alarmContent;
    private String alarmStatus;
    private LocalDateTime alarmTime;
    private LocalDateTime closeTime;
}
