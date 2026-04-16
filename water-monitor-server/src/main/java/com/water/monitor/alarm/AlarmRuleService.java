package com.water.monitor.alarm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.water.monitor.alarm.dto.RulePageQuery;
import com.water.monitor.alarm.dto.RuleSaveRequest;
import com.water.monitor.common.ApiException;
import com.water.monitor.common.PageResult;
import com.water.monitor.entity.WmAlarmRule;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AlarmRuleService {

    private final AlarmRuleMapper alarmRuleMapper;

    public AlarmRuleService(AlarmRuleMapper alarmRuleMapper) {
        this.alarmRuleMapper = alarmRuleMapper;
    }

    public PageResult<Map<String, Object>> page(RulePageQuery query) {
        Page<Map<String, Object>> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<Map<String, Object>> result = alarmRuleMapper.selectRulePage(page, query);
        return PageResult.from(result);
    }

    public Long add(RuleSaveRequest request) {
        WmAlarmRule rule = new WmAlarmRule();
        apply(rule, request);
        alarmRuleMapper.insert(rule);
        return rule.getId();
    }

    public void update(RuleSaveRequest request) {
        if (request.getId() == null) {
            throw new ApiException("规则ID不能为空");
        }
        WmAlarmRule rule = requireRule(request.getId());
        apply(rule, request);
        alarmRuleMapper.updateById(rule);
    }

    public void delete(Long id) {
        requireRule(id);
        alarmRuleMapper.deleteById(id);
    }

    public WmAlarmRule findEnabledByType(String type, String metricType) {
        if (metricType != null && !metricType.isBlank()) {
            WmAlarmRule exact = alarmRuleMapper.selectOne(new LambdaQueryWrapper<WmAlarmRule>()
                    .eq(WmAlarmRule::getEnabled, 1)
                    .eq(WmAlarmRule::getRuleType, type)
                    .eq(WmAlarmRule::getMetricType, metricType)
                    .last("LIMIT 1"));
            if (exact != null) {
                return exact;
            }
        }

        QueryWrapper<WmAlarmRule> wrapper = new QueryWrapper<>();
        wrapper.eq("enabled", 1)
                .eq("rule_type", type)
                .and(w -> w.eq("metric_type", "全部").or().isNull("metric_type"))
                .last("LIMIT 1");
        return alarmRuleMapper.selectOne(wrapper);
    }

    private WmAlarmRule requireRule(Long id) {
        WmAlarmRule rule = alarmRuleMapper.selectById(id);
        if (rule == null) {
            throw new ApiException("规则不存在");
        }
        return rule;
    }

    private void apply(WmAlarmRule target, RuleSaveRequest request) {
        target.setRuleName(request.getName());
        target.setRuleType(request.getType());
        target.setMetricType(request.getMetric());
        target.setThresholdValue(request.getThreshold());
        target.setEnabled(request.getEnabled());
        target.setRemark(request.getRemark());
    }
}
