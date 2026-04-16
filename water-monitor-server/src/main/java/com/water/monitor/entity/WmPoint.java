package com.water.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("wm_point")
public class WmPoint {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String pointCode;
    private String pointName;
    private Long deviceId;
    private String metricType;
    private String unit;
    private Double upperLimit;
    private Double lowerLimit;
    private Integer enabled;
}
