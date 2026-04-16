package com.water.monitor.workorder.dto;

import lombok.Data;

@Data
public class WorkOrderPageQuery {

    private long pageNum = 1;
    private long pageSize = 10;
    private String code;
    private String title;
    private String assignee;
    private String status;
}
