package com.water.monitor.alarm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RuleSaveRequest {

    private Long id;

    @NotBlank(message = "规则名称不能为空")
    private String name;

    @NotBlank(message = "规则类型不能为空")
    private String type;

    @NotBlank(message = "指标类型不能为空")
    private String metric;

    @NotNull(message = "阈值不能为空")
    private Double threshold;

    @NotNull(message = "启用状态不能为空")
    private Integer enabled;

    private String remark;
}
