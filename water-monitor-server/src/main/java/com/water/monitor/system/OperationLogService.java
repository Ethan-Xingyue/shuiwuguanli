package com.water.monitor.system;

import com.water.monitor.entity.SysLog;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperationLogService {

    private final SysLogMapper sysLogMapper;

    public OperationLogService(SysLogMapper sysLogMapper) {
        this.sysLogMapper = sysLogMapper;
    }

    public void save(String username, String type, String content) {
        SysLog log = new SysLog();
        log.setUsername(username == null ? "unknown" : username);
        log.setOperationType(type);
        log.setOperationContent(content);
        log.setOperationTime(LocalDateTime.now());
        sysLogMapper.insert(log);
    }
}
