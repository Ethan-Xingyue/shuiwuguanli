package com.water.monitor.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImportResultRow {

    private int rowNum;
    private String reason;
}
