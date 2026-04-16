<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>首页驾驶舱</h2>
        <p>展示设备状态、异常告警、工单处理等核心运营指标（实时接口数据）</p>
      </div>
      <el-space>
        <el-button type="primary" :loading="loading" @click="loadData">刷新数据</el-button>
      </el-space>
    </div>

    <section class="summary-grid">
      <article v-for="item in dashboardSummary" :key="item.title" class="summary-card">
        <div class="summary-label">{{ item.title }}</div>
        <div class="summary-value">{{ item.value }}</div>
        <div :class="trendClass(item.status)">{{ item.trend }}</div>
      </article>
    </section>

    <section class="panel panel--glass rings-panel">
      <div class="panel-head">
        <h3>系统健康度</h3>
        <span class="info-muted">最近 1 小时</span>
      </div>
      <div class="ring-grid">
        <MetricRing
          v-for="metric in healthMetrics"
          :key="metric.label"
          :label="metric.label"
          :value="metric.value"
          :subtitle="metric.subtitle"
        />
        <div class="micro-chart">
          <h4>24h 告警波动</h4>
          <EChartBox :option="microLineOption" size="compact" />
        </div>
      </div>
    </section>

    <section class="chart-grid">
      <div class="panel panel--table">
        <div class="panel-head">
          <h3>近 7 天告警趋势</h3>
          <span class="info-muted">单位：条</span>
        </div>
        <EChartBox :option="alarmTrendOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <h3>告警类型分布</h3>
          <span class="info-muted">越限 / 突变 / 冻结 / 离线</span>
        </div>
        <EChartBox :option="alarmPieOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <h3>工单状态分布</h3>
          <span class="info-muted">待处理 / 处理中 / 已完成 / 已关闭</span>
        </div>
        <EChartBox :option="workOrderOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <h3>区域设备在线率</h3>
          <span class="info-muted">单位：%</span>
        </div>
        <EChartBox :option="areaBarOption" />
      </div>
    </section>

    <section class="panel panel--table">
      <div class="panel-head">
        <h3>最新告警</h3>
      </div>
      <el-table class="data-table" :data="latestAlarms" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="alarmType" label="告警类型" />
        <el-table-column prop="level" label="级别">
          <template #default="scope">
            <span :class="scope.row.level === '高' ? 'tag-danger' : 'tag-warn'">{{ scope.row.level }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="alarmTime" label="告警时间" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import EChartBox from '../../components/EChartBox.vue';
import MetricRing from '../../components/MetricRing.vue';
import {
  getAlarmTrend,
  getAlarmTypeStats,
  getAreaOnlineRate,
  getDashboardSummary,
  getDeviceStats,
  getLatestAlarms,
  getWorkOrderStats,
} from '../../api/dashboard';

const axisColor = '#93a4b7';
const splitLineColor = '#e1e8f0';

const loading = ref(false);
const summary = ref({
  deviceTotal: 0,
  onlineDevices: 0,
  offlineDevices: 0,
  todayAlarms: 0,
  pendingWorkOrders: 0,
});
const alarmTrend = ref([]);
const alarmTypeStats = ref([]);
const workOrderStats = ref([]);
const deviceStats = ref([]);
const areaOnlineRate = ref([]);
const latestAlarms = ref([]);

const dashboardSummary = computed(() => {
  const total = summary.value.deviceTotal || 0;
  const online = summary.value.onlineDevices || 0;
  const offline = summary.value.offlineDevices || 0;
  const onlineRate = total > 0 ? ((online / total) * 100).toFixed(1) : '0.0';

  return [
    { title: '设备总数', value: total, trend: `在线 ${online} 台`, status: 'ok' },
    { title: '在线设备数', value: online, trend: `${onlineRate}%`, status: 'ok' },
    { title: '离线设备数', value: offline, trend: `占比 ${total > 0 ? ((offline / total) * 100).toFixed(1) : '0.0'}%`, status: offline > 0 ? 'warn' : 'ok' },
    { title: '今日告警数', value: summary.value.todayAlarms || 0, trend: '实时统计', status: (summary.value.todayAlarms || 0) > 30 ? 'danger' : 'warn' },
    { title: '待处理工单', value: summary.value.pendingWorkOrders || 0, trend: '待闭环', status: (summary.value.pendingWorkOrders || 0) > 20 ? 'danger' : 'warn' },
  ];
});

const healthMetrics = computed(() => {
  const statsMap = new Map(deviceStats.value.map((item) => [item.name, Number(item.value || 0)]));
  const online = statsMap.get('在线') || 0;
  const offline = statsMap.get('离线') || 0;
  const fault = statsMap.get('故障') || 0;
  const total = online + offline + fault;
  const onlineRate = total > 0 ? Math.round((online / total) * 100) : 0;

  const done = workOrderStats.value
    .filter((item) => ['已完成', '已关闭'].includes(item.name))
    .reduce((sum, item) => sum + Number(item.value || 0), 0);
  const workTotal = workOrderStats.value.reduce((sum, item) => sum + Number(item.value || 0), 0);
  const closureRate = workTotal > 0 ? Math.round((done / workTotal) * 100) : 0;

  const avgArea = areaOnlineRate.value.length
    ? Math.round(areaOnlineRate.value.reduce((sum, item) => sum + Number(item.rate || 0), 0) / areaOnlineRate.value.length)
    : 0;

  return [
    { label: '设备在线率', value: onlineRate, subtitle: `在线 ${online} / 总计 ${total}` },
    { label: '工单闭环率', value: closureRate, subtitle: `闭环 ${done} / 总计 ${workTotal}` },
    { label: '区域均值', value: avgArea, subtitle: `基于 ${areaOnlineRate.value.length} 个区域` },
  ];
});

const alarmTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
  },
  grid: {
    left: 36,
    right: 18,
    top: 22,
    bottom: 24,
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: alarmTrend.value.map((item) => item.date),
    axisLine: { lineStyle: { color: axisColor } },
    axisLabel: { color: axisColor },
  },
  yAxis: {
    type: 'value',
    axisLabel: { color: axisColor },
    splitLine: { lineStyle: { color: splitLineColor } },
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 7,
      lineStyle: { width: 2.4, color: '#1c69b3' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(28, 105, 179, 0.26)' },
          { offset: 1, color: 'rgba(28, 105, 179, 0.04)' },
        ]),
      },
      data: alarmTrend.value.map((item) => Number(item.total || 0)),
    },
  ],
}));

const alarmPieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
  },
  legend: {
    bottom: 6,
    textStyle: { color: axisColor },
  },
  series: [
    {
      type: 'pie',
      radius: ['46%', '67%'],
      center: ['50%', '45%'],
      itemStyle: {
        borderColor: '#f7f9fc',
        borderWidth: 2,
      },
      label: {
        formatter: '{b}: {d}%',
      },
      data: alarmTypeStats.value,
      color: ['#1c69b3', '#2f82cb', '#8ab6dd', '#c7904f', '#bf5650'],
    },
  ],
}));

const workOrderOption = computed(() => ({
  tooltip: {
    trigger: 'item',
  },
  legend: {
    orient: 'vertical',
    right: 6,
    top: 'middle',
    textStyle: { color: axisColor },
  },
  series: [
    {
      type: 'pie',
      radius: ['50%', '71%'],
      center: ['34%', '50%'],
      label: {
        show: false,
      },
      data: workOrderStats.value,
      color: ['#cf9b5e', '#2f82cb', '#3f9f67', '#97aac0'],
    },
  ],
}));

const areaBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: {
    left: 38,
    right: 18,
    top: 24,
    bottom: 26,
  },
  xAxis: {
    type: 'category',
    data: areaOnlineRate.value.map((item) => item.area),
    axisLabel: {
      interval: 0,
      rotate: 10,
      color: axisColor,
    },
  },
  yAxis: {
    type: 'value',
    max: 100,
    axisLabel: { color: axisColor },
    splitLine: { lineStyle: { color: splitLineColor } },
  },
  series: [
    {
      type: 'bar',
      barWidth: '42%',
      data: areaOnlineRate.value.map((item) => Number(item.rate || 0)),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#1c69b3' },
          { offset: 1, color: '#5d9ed5' },
        ]),
        borderRadius: [4, 4, 0, 0],
      },
    },
  ],
}));

const microLineOption = computed(() => ({
  grid: {
    left: 10,
    right: 10,
    top: 12,
    bottom: 12,
  },
  xAxis: {
    type: 'category',
    show: false,
    data: alarmTrend.value.map((item) => item.date),
  },
  yAxis: {
    type: 'value',
    show: false,
  },
  series: [
    {
      type: 'line',
      smooth: true,
      showSymbol: false,
      lineStyle: {
        width: 2,
        color: '#2f82cb',
      },
      areaStyle: {
        color: 'rgba(47, 130, 203, 0.18)',
      },
      data: alarmTrend.value.map((item) => Number(item.total || 0)),
    },
  ],
}));

function trendClass(status) {
  if (status === 'danger') {
    return 'tag-danger';
  }

  if (status === 'warn') {
    return 'tag-warn';
  }

  return 'tag-ok';
}

function statusClass(status) {
  if (status === '未处理') {
    return 'tag-danger';
  }

  if (status === '处理中') {
    return 'tag-warn';
  }

  if (status === '已关闭') {
    return 'tag-neutral';
  }

  return 'tag-ok';
}

async function loadData() {
  loading.value = true;
  try {
    const [summaryRes, trendRes, alarmTypeRes, workRes, deviceRes, areaRes, latestRes] = await Promise.all([
      getDashboardSummary(),
      getAlarmTrend(),
      getAlarmTypeStats(),
      getWorkOrderStats(),
      getDeviceStats(),
      getAreaOnlineRate(),
      getLatestAlarms(),
    ]);

    summary.value = summaryRes || summary.value;
    alarmTrend.value = Array.isArray(trendRes) ? trendRes : [];
    alarmTypeStats.value = Array.isArray(alarmTypeRes) ? alarmTypeRes : [];
    workOrderStats.value = Array.isArray(workRes) ? workRes : [];
    deviceStats.value = Array.isArray(deviceRes) ? deviceRes : [];
    areaOnlineRate.value = Array.isArray(areaRes) ? areaRes : [];
    latestAlarms.value = Array.isArray(latestRes) ? latestRes : [];
  } catch (error) {
    ElMessage.error(error.message || '加载驾驶舱数据失败');
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 0.75rem;
}

.summary-card {
  border-radius: var(--radius-sm);
  background: linear-gradient(170deg, var(--surface), color-mix(in srgb, var(--brand-100) 30%, var(--surface)));
  border: 1px solid var(--line-soft);
  box-shadow: var(--shadow-panel);
  padding: 0.875rem;
  animation: rise-in var(--motion-slow) var(--ease-emphasis) both;
}

.summary-card:nth-child(2) {
  animation-delay: 40ms;
}

.summary-card:nth-child(3) {
  animation-delay: 80ms;
}

.summary-card:nth-child(4) {
  animation-delay: 120ms;
}

.summary-card:nth-child(5) {
  animation-delay: 160ms;
}

.summary-label {
  color: var(--text-secondary);
  font-size: 0.8125rem;
}

.summary-value {
  margin-top: 0.5rem;
  font-size: clamp(1.5rem, 1.2rem + 0.7vw, 1.9rem);
  font-weight: 600;
}

.rings-panel {
  padding-bottom: 0.875rem;
}

.ring-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.625rem;
  align-items: center;
}

.micro-chart {
  border-radius: var(--radius-sm);
  border: 1px solid var(--line-soft);
  background: var(--surface-muted);
  padding: 0.625rem;
}

.micro-chart h4 {
  margin: 0 0 0.35rem;
  font-size: 0.8125rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.75rem;
}

@media (max-width: 77.5rem) {
  .summary-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .ring-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 56rem) {
  .summary-grid,
  .chart-grid,
  .ring-grid {
    grid-template-columns: 1fr;
  }
}
</style>
