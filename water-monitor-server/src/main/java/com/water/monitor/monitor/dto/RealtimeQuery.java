package com.water.monitor.monitor.dto;

import lombok.Data;

@Data
public class RealtimeQuery {

    private String area;
    private String deviceName;
    private String metricType;
}
