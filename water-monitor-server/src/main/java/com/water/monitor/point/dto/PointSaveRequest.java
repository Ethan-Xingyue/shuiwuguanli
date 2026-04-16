package com.water.monitor.point.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PointSaveRequest {

    private Long id;

    @NotBlank(message = "测点编码不能为空")
    private String code;

    @NotBlank(message = "测点名称不能为空")
    private String name;

    @NotNull(message = "设备不能为空")
    private Long deviceId;

    @NotBlank(message = "指标类型不能为空")
    private String metricType;

    @NotBlank(message = "单位不能为空")
    private String unit;

    @NotNull(message = "上限不能为空")
    private Double upper;

    @NotNull(message = "下限不能为空")
    private Double lower;

    @NotNull(message = "启用状态不能为空")
    private Integer enabled;
}
