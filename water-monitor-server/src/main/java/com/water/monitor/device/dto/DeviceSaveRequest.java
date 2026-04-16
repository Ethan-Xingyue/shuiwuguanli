package com.water.monitor.device.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceSaveRequest {

    private Long id;

    @NotBlank(message = "设备编码不能为空")
    private String code;

    @NotBlank(message = "设备名称不能为空")
    private String name;

    @NotBlank(message = "设备类型不能为空")
    private String type;

    @NotBlank(message = "区域不能为空")
    private String area;

    @NotBlank(message = "安装地址不能为空")
    private String address;

    @NotBlank(message = "设备状态不能为空")
    private String status;

    private String remark;
}
