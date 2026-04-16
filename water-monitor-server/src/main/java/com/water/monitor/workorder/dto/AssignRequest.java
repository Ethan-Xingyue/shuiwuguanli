package com.water.monitor.workorder.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignRequest {

    @NotNull(message = "处理人不能为空")
    private Long assigneeId;
}
