package com.water.monitor.device;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.device.dto.DevicePageQuery;
import com.water.monitor.device.dto.DeviceSaveRequest;
import com.water.monitor.entity.WmDevice;
import com.water.monitor.entity.WmPoint;
import com.water.monitor.point.PointMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final PointMapper pointMapper;

    public DeviceService(DeviceMapper deviceMapper, PointMapper pointMapper) {
        this.deviceMapper = deviceMapper;
        this.pointMapper = pointMapper;
    }

    public PageResult<Map<String, Object>> page(DevicePageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = deviceMapper.selectDevicePage(page, query);
        return PageResult.from(result);
    }

    public Map<String, Object> detail(Long id) {
        WmDevice device = requireDevice(id);
        return toMap(device);
    }

    public Long add(DeviceSaveRequest request) {
        ensureCodeUnique(request.getCode(), null);
        WmDevice device = new WmDevice();
        apply(device, request);
        device.setCreateTime(LocalDateTime.now());
        deviceMapper.insert(device);
        return device.getId();
    }

    public void update(DeviceSaveRequest request) {
        if (request.getId() == null) {
            throw new ApiException("设备ID不能为空");
        }
        WmDevice current = requireDevice(request.getId());
        ensureCodeUnique(request.getCode(), request.getId());
        apply(current, request);
        deviceMapper.updateById(current);
    }

    public void delete(Long id) {
        requireDevice(id);
        Long pointCount = pointMapper.selectCount(new LambdaQueryWrapper<WmPoint>().eq(WmPoint::getDeviceId, id));
        if (pointCount != null && pointCount > 0) {
            throw new ApiException("设备下存在测点，无法删除");
        }
        deviceMapper.deleteById(id);
    }

    public List<Map<String, Object>> options() {
        List<WmDevice> devices = deviceMapper.selectList(new LambdaQueryWrapper<WmDevice>().orderByAsc(WmDevice::getId));
        return devices.stream().map(device -> {
            Map<String, Object> item = new HashMap<>();
            item.put("value", device.getId());
            item.put("label", device.getDeviceName());
            item.put("code", device.getDeviceCode());
            return item;
        }).toList();
    }

    private void apply(WmDevice target, DeviceSaveRequest request) {
        target.setDeviceCode(request.getCode());
        target.setDeviceName(request.getName());
        target.setDeviceType(request.getType());
        target.setAreaName(request.getArea());
        target.setInstallAddress(request.getAddress());
        target.setStatus(request.getStatus());
        target.setRemark(request.getRemark());
    }

    private void ensureCodeUnique(String code, Long currentId) {
        WmDevice existing = deviceMapper.selectOne(new LambdaQueryWrapper<WmDevice>()
                .eq(WmDevice::getDeviceCode, code)
                .last("LIMIT 1"));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new ApiException("设备编码已存在");
        }
    }

    private WmDevice requireDevice(Long id) {
        WmDevice device = deviceMapper.selectById(id);
        if (device == null) {
            throw new ApiException("设备不存在");
        }
        return device;
    }

    private Map<String, Object> toMap(WmDevice device) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", device.getId());
        map.put("code", device.getDeviceCode());
        map.put("name", device.getDeviceName());
        map.put("type", device.getDeviceType());
        map.put("area", device.getAreaName());
        map.put("address", device.getInstallAddress());
        map.put("status", device.getStatus());
        map.put("remark", device.getRemark());
        map.put("createTime", device.getCreateTime());
        return map;
    }
}
