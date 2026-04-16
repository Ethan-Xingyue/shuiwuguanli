package com.water.monitor.point;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.WmDevice;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.monitor.MonitorDataMapper;
import com.water.monitor.point.dto.PointPageQuery;
import com.water.monitor.point.dto.PointSaveRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PointService {

    private final PointMapper pointMapper;
    private final MonitorDataMapper monitorDataMapper;
    private final com.water.monitor.device.DeviceMapper deviceMapper;

    public PointService(PointMapper pointMapper,
                        MonitorDataMapper monitorDataMapper,
                        com.water.monitor.device.DeviceMapper deviceMapper) {
        this.pointMapper = pointMapper;
        this.monitorDataMapper = monitorDataMapper;
        this.deviceMapper = deviceMapper;
    }

    public PageResult<Map<String, Object>> page(PointPageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = pointMapper.selectPointPage(page, query);
        return PageResult.from(result);
    }

    public Long add(PointSaveRequest request) {
        ensureDeviceExist(request.getDeviceId());
        ensureCodeUnique(request.getCode(), null);
        WmPoint point = new WmPoint();
        apply(point, request);
        pointMapper.insert(point);
        return point.getId();
    }

    public void update(PointSaveRequest request) {
        if (request.getId() == null) {
            throw new ApiException("测点ID不能为空");
        }
        WmPoint current = requirePoint(request.getId());
        ensureDeviceExist(request.getDeviceId());
        ensureCodeUnique(request.getCode(), request.getId());
        apply(current, request);
        pointMapper.updateById(current);
    }

    public void delete(Long id) {
        requirePoint(id);
        Long count = monitorDataMapper.selectCount(new LambdaQueryWrapper<com.water.monitor.entity.WmMonitorData>()
                .eq(com.water.monitor.entity.WmMonitorData::getPointId, id));
        if (count != null && count > 0) {
            throw new ApiException("测点已有监测数据，无法删除");
        }
        pointMapper.deleteById(id);
    }

    public List<Map<String, Object>> deviceOptions() {
        return pointMapper.selectDeviceOptions();
    }

    public List<Map<String, Object>> pointOptions(Long deviceId) {
        LambdaQueryWrapper<WmPoint> wrapper = new LambdaQueryWrapper<>();
        if (deviceId != null) {
            wrapper.eq(WmPoint::getDeviceId, deviceId);
        }
        wrapper.orderByAsc(WmPoint::getId);
        List<WmPoint> points = pointMapper.selectList(wrapper);
        return points.stream().map(point -> {
            Map<String, Object> item = new HashMap<>();
            item.put("value", point.getId());
            item.put("label", point.getPointName());
            item.put("deviceId", point.getDeviceId());
            item.put("code", point.getPointCode());
            return item;
        }).toList();
    }

    public WmPoint requirePoint(Long id) {
        WmPoint point = pointMapper.selectById(id);
        if (point == null) {
            throw new ApiException("测点不存在");
        }
        return point;
    }

    private void ensureDeviceExist(Long deviceId) {
        WmDevice device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw new ApiException("设备不存在");
        }
    }

    private void ensureCodeUnique(String code, Long currentId) {
        WmPoint existing = pointMapper.selectOne(new LambdaQueryWrapper<WmPoint>()
                .eq(WmPoint::getPointCode, code)
                .last("LIMIT 1"));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new ApiException("测点编码已存在");
        }
    }

    private void apply(WmPoint target, PointSaveRequest request) {
        target.setPointCode(request.getCode());
        target.setPointName(request.getName());
        target.setDeviceId(request.getDeviceId());
        target.setMetricType(request.getMetricType());
        target.setUnit(request.getUnit());
        target.setUpperLimit(request.getUpper());
        target.setLowerLimit(request.getLower());
        target.setEnabled(request.getEnabled());
    }
}
