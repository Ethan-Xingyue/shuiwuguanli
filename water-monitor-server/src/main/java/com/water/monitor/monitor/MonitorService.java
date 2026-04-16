package com.water.monitor.monitor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.WmDevice;
import com.water.monitor.entity.WmMonitorData;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.monitor.dto.HistoryQuery;
import com.water.monitor.monitor.dto.ImportResultRow;
import com.water.monitor.monitor.dto.MonitorImportResponse;
import com.water.monitor.monitor.dto.RealtimeQuery;
import com.water.monitor.point.PointMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
public class MonitorService {

    private static final DateTimeFormatter CSV_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");

    private final MonitorDataMapper monitorDataMapper;
    private final com.water.monitor.device.DeviceMapper deviceMapper;
    private final PointMapper pointMapper;
    private final com.water.monitor.alarm.AlarmService alarmService;

    public MonitorService(MonitorDataMapper monitorDataMapper,
                          com.water.monitor.device.DeviceMapper deviceMapper,
                          PointMapper pointMapper,
                          com.water.monitor.alarm.AlarmService alarmService) {
        this.monitorDataMapper = monitorDataMapper;
        this.deviceMapper = deviceMapper;
        this.pointMapper = pointMapper;
        this.alarmService = alarmService;
    }

    public Map<String, Object> realtime(RealtimeQuery query) {
        List<Map<String, Object>> rows = monitorDataMapper.selectRealtimeRows(query);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", rows);
        result.put("kpis", buildKpis(rows));
        return result;
    }

    public PageResult<Map<String, Object>> history(HistoryQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = monitorDataMapper.selectHistoryPage(page, query);
        return PageResult.from(result);
    }

    public MonitorImportResponse importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException("导入文件不能为空");
        }

        MonitorImportResponse response = new MonitorImportResponse();
        Map<String, WmDevice> deviceCache = new HashMap<>();
        Map<String, WmPoint> pointCache = new HashMap<>();

        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
            importFromExcel(file, response, deviceCache, pointCache);
        } else {
            importFromCsv(file, response, deviceCache, pointCache);
        }

        return response;
    }

    private void importFromCsv(MultipartFile file,
                               MonitorImportResponse response,
                               Map<String, WmDevice> deviceCache,
                               Map<String, WmPoint> pointCache) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int rowNum = 0;
            while ((line = reader.readLine()) != null) {
                rowNum++;
                if (line.isBlank()) {
                    continue;
                }
                if (rowNum == 1 && line.toLowerCase(Locale.ROOT).contains("device_code")) {
                    continue;
                }

                response.setTotal(response.getTotal() + 1);
                try {
                    String[] parts = line.split(",");
                    if (parts.length < 4) {
                        throw new ApiException("字段数量不足");
                    }
                    saveData(parts[0].trim(), parts[1].trim(), parseTime(parts[2].trim()), Double.parseDouble(parts[3].trim()), deviceCache, pointCache);
                    response.setSuccess(response.getSuccess() + 1);
                } catch (Exception ex) {
                    response.setFailed(response.getFailed() + 1);
                    response.getFailedRows().add(new ImportResultRow(rowNum, ex.getMessage()));
                }
            }
        } catch (IOException ex) {
            throw new ApiException("读取导入文件失败: " + ex.getMessage());
        }
    }

    private void importFromExcel(MultipartFile file,
                                 MonitorImportResponse response,
                                 Map<String, WmDevice> deviceCache,
                                 Map<String, WmPoint> pointCache) {
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int rowNum = 0;
            for (Row row : sheet) {
                rowNum++;
                String deviceCode = textCell(row, 0, formatter);
                String pointCode = textCell(row, 1, formatter);
                String timeText = textCell(row, 2, formatter);
                String valueText = textCell(row, 3, formatter);

                if (rowNum == 1 && deviceCode.toLowerCase(Locale.ROOT).contains("device_code")) {
                    continue;
                }
                if (deviceCode.isBlank() && pointCode.isBlank() && timeText.isBlank() && valueText.isBlank()) {
                    continue;
                }

                response.setTotal(response.getTotal() + 1);
                try {
                    LocalDateTime collectTime = parseCellTime(row.getCell(2), timeText);
                    double metricValue = Double.parseDouble(valueText);
                    saveData(deviceCode, pointCode, collectTime, metricValue, deviceCache, pointCache);
                    response.setSuccess(response.getSuccess() + 1);
                } catch (Exception ex) {
                    response.setFailed(response.getFailed() + 1);
                    response.getFailedRows().add(new ImportResultRow(rowNum, ex.getMessage()));
                }
            }
        } catch (Exception ex) {
            throw new ApiException("读取Excel失败: " + ex.getMessage());
        }
    }

    private void saveData(String deviceCode,
                          String pointCode,
                          LocalDateTime collectTime,
                          double metricValue,
                          Map<String, WmDevice> deviceCache,
                          Map<String, WmPoint> pointCache) {
        if (deviceCode.isBlank() || pointCode.isBlank()) {
            throw new ApiException("设备编码或测点编码不能为空");
        }

        WmDevice device = loadDevice(deviceCode, deviceCache);
        WmPoint point = loadPoint(pointCode, pointCache);
        if (!Objects.equals(point.getDeviceId(), device.getId())) {
            throw new ApiException("设备与测点不匹配");
        }

        WmMonitorData data = new WmMonitorData();
        data.setDeviceId(device.getId());
        data.setPointId(point.getId());
        data.setCollectTime(collectTime);
        data.setMetricValue(metricValue);
        data.setCreateTime(LocalDateTime.now());
        data.setDataStatus(isAbnormal(metricValue, point) ? "abnormal" : "normal");
        monitorDataMapper.insert(data);
        alarmService.detect(data, point);
    }

    private WmDevice loadDevice(String deviceCode, Map<String, WmDevice> cache) {
        if (cache.containsKey(deviceCode)) {
            return cache.get(deviceCode);
        }
        WmDevice device = deviceMapper.selectOne(new LambdaQueryWrapper<WmDevice>()
                .eq(WmDevice::getDeviceCode, deviceCode)
                .last("LIMIT 1"));
        if (device == null) {
            throw new ApiException("设备不存在: " + deviceCode);
        }
        cache.put(deviceCode, device);
        return device;
    }

    private WmPoint loadPoint(String pointCode, Map<String, WmPoint> cache) {
        if (cache.containsKey(pointCode)) {
            return cache.get(pointCode);
        }
        WmPoint point = pointMapper.selectOne(new LambdaQueryWrapper<WmPoint>()
                .eq(WmPoint::getPointCode, pointCode)
                .last("LIMIT 1"));
        if (point == null) {
            throw new ApiException("测点不存在: " + pointCode);
        }
        cache.put(pointCode, point);
        return point;
    }

    private String textCell(Row row, int index, DataFormatter formatter) {
        Cell cell = row.getCell(index);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private LocalDateTime parseCellTime(Cell cell, String fallbackText) {
        if (cell != null && DateUtil.isCellDateFormatted(cell)) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(cell.getDateCellValue().getTime()), ZONE_ID);
        }
        return parseTime(fallbackText);
    }

    private LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text, CSV_TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new ApiException("时间格式错误: " + text);
        }
    }

    private boolean isAbnormal(double value, WmPoint point) {
        return (point.getUpperLimit() != null && value > point.getUpperLimit())
                || (point.getLowerLimit() != null && value < point.getLowerLimit());
    }

    private List<Map<String, Object>> buildKpis(List<Map<String, Object>> rows) {
        Map<String, List<Map<String, Object>>> grouped = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String metricType = String.valueOf(row.get("metricType"));
            grouped.computeIfAbsent(metricType, key -> new ArrayList<>()).add(row);
        }

        List<Map<String, Object>> kpis = new ArrayList<>();
        grouped.forEach((metricType, values) -> {
            double sum = 0D;
            double max = Double.MIN_VALUE;
            double min = Double.MAX_VALUE;
            int abnormal = 0;
            String unit = "";
            for (Map<String, Object> item : values) {
                double value = Double.parseDouble(String.valueOf(item.get("value")));
                sum += value;
                max = Math.max(max, value);
                min = Math.min(min, value);
                if ("abnormal".equals(item.get("status"))) {
                    abnormal++;
                }
                if (item.get("unit") != null) {
                    unit = String.valueOf(item.get("unit"));
                }
            }

            Map<String, Object> kpi = new HashMap<>();
            kpi.put("label", "平均" + metricType);
            kpi.put("value", format(sum / values.size(), unit));
            kpi.put("max", format(max, unit));
            kpi.put("min", format(min, unit));
            kpi.put("abnormal", abnormal);
            kpis.add(kpi);
        });

        return kpis;
    }

    private String format(double value, String unit) {
        return String.format(Locale.ROOT, "%.2f %s", value, unit == null ? "" : unit).trim();
    }
}
