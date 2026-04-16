package com.water.monitor.workorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FinishRequest {

    @NotBlank(message = "处理结果不能为空")
    private String handleResult;
}
