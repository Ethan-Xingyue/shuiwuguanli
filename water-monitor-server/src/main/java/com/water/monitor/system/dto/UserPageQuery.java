package com.water.monitor.system.dto;

import lombok.Data;

@Data
public class UserPageQuery {
    private long pageNum = 1;
    private long pageSize = 10;
    private String username;
    private String name;
    private String role;
    private String status;
}
