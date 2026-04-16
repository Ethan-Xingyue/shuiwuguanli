package com.water.monitor.alarm.dto;

import lombok.Data;

@Data
public class RulePageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private String name;
    private String type;
    private String metric;
    private Integer enabled;
}
