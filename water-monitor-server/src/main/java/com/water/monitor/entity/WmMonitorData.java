package com.water.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wm_monitor_data")
public class WmMonitorData {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deviceId;
    private Long pointId;
    private LocalDateTime collectTime;
    private Double metricValue;
    private String dataStatus;
    private LocalDateTime createTime;
}
