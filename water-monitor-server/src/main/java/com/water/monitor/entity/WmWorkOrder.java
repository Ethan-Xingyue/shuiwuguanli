package com.water.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wm_work_order")
public class WmWorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String workOrderCode;
    private Long sourceAlarmId;
    private String title;
    private String content;
    private Long assigneeId;
    private String status;
    private String handleResult;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
}
