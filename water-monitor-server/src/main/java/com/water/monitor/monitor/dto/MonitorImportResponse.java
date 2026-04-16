package com.water.monitor.monitor.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MonitorImportResponse {

    private int total;
    private int success;
    private int failed;
    private List<ImportResultRow> failedRows = new ArrayList<>();
}
