package com.water.monitor.device.dto;

import lombok.Data;

@Data
public class DevicePageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private String name;
    private String type;
    private String area;
    private String status;
}
