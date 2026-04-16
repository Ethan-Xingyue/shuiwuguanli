package com.water.monitor.point.dto;

import lombok.Data;

@Data
public class PointPageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private Long deviceId;
    private String name;
    private String metricType;
    private Integer enabled;
}
