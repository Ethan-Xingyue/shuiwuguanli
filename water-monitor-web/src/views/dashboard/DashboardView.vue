<template>
  <div class="page-shell dashboard">
    <header class="dashboard-head">
      <div>
        <span class="eyebrow">Overview</span>
        <h2 class="display-md">首页驾驶舱</h2>
        <p>实时态势 · 异常告警 · 工单闭环 —— 一屏掌握城市水网运行</p>
      </div>
      <div class="dashboard-head__actions">
        <span class="live-indicator">
          <span class="live-dot" />
          <span>实时连接</span>
          <span class="live-time">{{ updatedAt }}</span>
        </span>
        <el-button type="primary" :loading="loading" @click="loadData">刷新数据</el-button>
      </div>
    </header>

    <AlarmTicker :items="latestAlarms" />

    <WaveDivider :height="48" />

    <section class="summary-grid">
      <SpotlightCard v-for="item in dashboardSummary" :key="item.title" class="summary-cell">
        <div class="summary-cell__top">
          <span class="summary-label">{{ item.title }}</span>
          <span :class="['summary-trend', `summary-trend--${item.status}`]">{{ item.trend }}</span>
        </div>
        <div class="summary-value">
          <CountUp :to="Number(item.value) || 0" :duration="900" />
        </div>
        <div class="summary-spark" :style="{ '--bar-color': statusColor(item.status) }">
          <span v-for="(b, i) in sparkBars(item.value)" :key="i" :style="{ height: `${b}%` }" />
        </div>
      </SpotlightCard>
    </section>

    <section class="panel rings-panel">
      <div class="panel-head">
        <div>
          <span class="eyebrow">Health</span>
          <h3>系统健康度</h3>
        </div>
        <span class="info-muted">最近 1 小时滚动统计</span>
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
          <span class="eyebrow">24h Burst</span>
          <h4>告警波动</h4>
          <EChartBox :option="microLineOption" size="compact" />
        </div>
      </div>
    </section>

    <section class="chart-grid">
      <div class="panel panel--table">
        <div class="panel-head">
          <div>
            <span class="eyebrow">Alarm Trend</span>
            <h3>近 7 天告警趋势</h3>
          </div>
          <span class="info-muted">单位：条</span>
        </div>
        <EChartBox :option="alarmTrendOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <div>
            <span class="eyebrow">Distribution</span>
            <h3>告警类型分布</h3>
          </div>
          <span class="info-muted">越限 / 突变 / 冻结 / 离线</span>
        </div>
        <EChartBox :option="alarmPieOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <div>
            <span class="eyebrow">Workflow</span>
            <h3>工单状态分布</h3>
          </div>
          <span class="info-muted">待处理 / 处理中 / 已完成 / 已关闭</span>
        </div>
        <EChartBox :option="workOrderOption" />
      </div>

      <div class="panel panel--table">
        <div class="panel-head">
          <div>
            <span class="eyebrow">Coverage</span>
            <h3>区域设备在线率</h3>
          </div>
          <span class="info-muted">单位：%</span>
        </div>
        <EChartBox :option="areaBarOption" />
      </div>
    </section>

    <section class="panel panel--table">
      <div class="panel-head">
        <div>
          <span class="eyebrow">Live</span>
          <h3>最新告警</h3>
        </div>
        <span class="info-muted">最多展示 10 条</span>
      </div>
      <el-table class="data-table" :data="latestAlarms" stripe>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="alarmType" label="告警类型" />
        <el-table-column prop="level" label="级别" width="80">
          <template #default="scope">
            <span :class="scope.row.level === '高' ? 'tag-danger' : 'tag-warn'">{{ scope.row.level }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="alarmTime" label="告警时间" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import EChartBox from '../../components/EChartBox.vue';
import MetricRing from '../../components/MetricRing.vue';
import SpotlightCard from '../../components/SpotlightCard.vue';
import CountUp from '../../components/CountUp.vue';
import AlarmTicker from '../../components/AlarmTicker.vue';
import WaveDivider from '../../components/WaveDivider.vue';
import {
  getAlarmTrend,
  getAlarmTypeStats,
  getAreaOnlineRate,
  getDashboardSummary,
  getDeviceStats,
  getLatestAlarms,
  getWorkOrderStats,
} from '../../api/dashboard';

// Apple-light palette for charts (Action Blue family + water tones)
const inkSubtle = '#6e6e73';
const hairline = 'rgba(15, 41, 69, 0.10)';
const tooltipBg = '#ffffff';
const tooltipBorder = 'rgba(15, 41, 69, 0.12)';
const tooltipText = '#1d1d1f';
const linPrimary = '#0066cc';
const linPrimaryHover = '#0077ed';
const palette = ['#0066cc', '#2997ff', '#155595', '#5d9ed5', '#b8741f'];

const loading = ref(false);
const updatedAt = ref('--:--:--');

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
    { title: '离线设备数', value: offline, trend: total > 0 ? `占比 ${((offline / total) * 100).toFixed(1)}%` : '--', status: offline > 0 ? 'warn' : 'ok' },
    { title: '今日告警数', value: summary.value.todayAlarms || 0, trend: '实时统计', status: (summary.value.todayAlarms || 0) > 30 ? 'danger' : 'warn' },
    { title: '待处理工单', value: summary.value.pendingWorkOrders || 0, trend: '待闭环', status: (summary.value.pendingWorkOrders || 0) > 20 ? 'danger' : 'warn' },
  ];
});

const healthMetrics = computed(() => {
  const statsMap = new Map(deviceStats.value.map((item) => [item.label || item.name, Number(item.value || 0)]));
  const onlineRate = statsMap.get('设备在线率') || 0;
  const pointHealth = statsMap.get('测点健康度') || 0;
  const dataIntegrity = statsMap.get('数据完整率') || 0;

  if (onlineRate || pointHealth || dataIntegrity) {
    return [
      { label: '设备在线率', value: onlineRate, subtitle: deviceStats.value[0]?.subtitle || '滚动 1 小时' },
      { label: '测点健康度', value: pointHealth, subtitle: deviceStats.value[1]?.subtitle || '稳定区间' },
      { label: '数据完整率', value: dataIntegrity, subtitle: deviceStats.value[2]?.subtitle || '缺包率低' },
    ];
  }

  const online = statsMap.get('在线') || 0;
  const offline = statsMap.get('离线') || 0;
  const fault = statsMap.get('故障') || 0;
  const total = online + offline + fault;
  const derived = total > 0 ? Math.round((online / total) * 100) : 0;

  const done = workOrderStats.value
    .filter((item) => ['已完成', '已关闭'].includes(item.name))
    .reduce((sum, item) => sum + Number(item.value || 0), 0);
  const workTotal = workOrderStats.value.reduce((sum, item) => sum + Number(item.value || 0), 0);
  const closureRate = workTotal > 0 ? Math.round((done / workTotal) * 100) : 0;

  const avgArea = areaOnlineRate.value.length
    ? Math.round(areaOnlineRate.value.reduce((sum, item) => sum + Number(item.rate || 0), 0) / areaOnlineRate.value.length)
    : 0;

  return [
    { label: '设备在线率', value: derived, subtitle: `在线 ${online} / 总计 ${total}` },
    { label: '工单闭环率', value: closureRate, subtitle: `闭环 ${done} / 总计 ${workTotal}` },
    { label: '区域均值', value: avgArea, subtitle: `${areaOnlineRate.value.length} 个区域` },
  ];
});

const alarmTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: tooltipBg,
    borderColor: tooltipBorder,
    borderWidth: 1,
    textStyle: { color: tooltipText, fontSize: 12 },
    extraCssText: 'border-radius: 10px; box-shadow: 0 8px 32px rgba(15, 41, 69, 0.12); backdrop-filter: blur(8px);',
  },
  grid: { left: 36, right: 18, top: 22, bottom: 24 },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: alarmTrend.value.map((item) => item.date),
    axisLine: { lineStyle: { color: hairline } },
    axisTick: { show: false },
    axisLabel: { color: inkSubtle, fontSize: 11 },
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: inkSubtle, fontSize: 11 },
    splitLine: { lineStyle: { color: hairline, type: 'dashed' } },
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 6,
      itemStyle: { color: linPrimary, borderColor: '#ffffff', borderWidth: 2 },
      lineStyle: { width: 2.4, color: linPrimary },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(0, 102, 204, 0.22)' },
          { offset: 1, color: 'rgba(0, 102, 204, 0)' },
        ]),
      },
      data: alarmTrend.value.map((item) => Number(item.total || 0)),
    },
  ],
}));

const alarmPieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: tooltipBg,
    borderColor: tooltipBorder,
    borderWidth: 1,
    textStyle: { color: tooltipText, fontSize: 12 },
    extraCssText: 'border-radius: 10px; box-shadow: 0 8px 32px rgba(15, 41, 69, 0.12);',
  },
  legend: { bottom: 4, textStyle: { color: inkSubtle, fontSize: 11 }, itemWidth: 8, itemHeight: 8 },
  series: [
    {
      type: 'pie',
      radius: ['48%', '70%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#ffffff', borderWidth: 2, borderRadius: 4 },
      label: {
        color: '#4a4a4d',
        fontSize: 11,
        formatter: '{b}\n{d}%',
      },
      labelLine: { lineStyle: { color: hairline } },
      data: alarmTypeStats.value,
      color: palette,
    },
  ],
}));

const workOrderOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: tooltipBg,
    borderColor: tooltipBorder,
    borderWidth: 1,
    textStyle: { color: tooltipText, fontSize: 12 },
    extraCssText: 'border-radius: 10px; box-shadow: 0 8px 32px rgba(15, 41, 69, 0.12);',
  },
  legend: { orient: 'vertical', right: 10, top: 'middle', textStyle: { color: inkSubtle, fontSize: 11 }, itemWidth: 8, itemHeight: 8 },
  series: [
    {
      type: 'pie',
      radius: ['52%', '72%'],
      center: ['36%', '50%'],
      itemStyle: { borderColor: '#ffffff', borderWidth: 2, borderRadius: 4 },
      label: { show: false },
      data: workOrderStats.value,
      color: palette,
    },
  ],
}));

const areaBarOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: tooltipBg,
    borderColor: tooltipBorder,
    borderWidth: 1,
    textStyle: { color: tooltipText, fontSize: 12 },
    extraCssText: 'border-radius: 10px; box-shadow: 0 8px 32px rgba(15, 41, 69, 0.12);',
  },
  grid: { left: 38, right: 18, top: 24, bottom: 28 },
  xAxis: {
    type: 'category',
    data: areaOnlineRate.value.map((item) => item.area),
    axisLine: { lineStyle: { color: hairline } },
    axisTick: { show: false },
    axisLabel: { interval: 0, rotate: 0, color: inkSubtle, fontSize: 11 },
  },
  yAxis: {
    type: 'value',
    max: 100,
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: inkSubtle, fontSize: 11, formatter: '{value}%' },
    splitLine: { lineStyle: { color: hairline, type: 'dashed' } },
  },
  series: [
    {
      type: 'bar',
      barWidth: '40%',
      data: areaOnlineRate.value.map((item) => Number(item.rate || 0)),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: linPrimaryHover },
          { offset: 1, color: linPrimary },
        ]),
        borderRadius: [6, 6, 0, 0],
      },
    },
  ],
}));

const microLineOption = computed(() => ({
  grid: { left: 8, right: 8, top: 8, bottom: 8 },
  xAxis: { type: 'category', show: false, data: alarmTrend.value.map((item) => item.date) },
  yAxis: { type: 'value', show: false },
  series: [
    {
      type: 'line',
      smooth: true,
      showSymbol: false,
      lineStyle: { width: 2, color: linPrimaryHover },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(41, 151, 255, 0.28)' },
          { offset: 1, color: 'rgba(41, 151, 255, 0)' },
        ]),
      },
      data: alarmTrend.value.map((item) => Number(item.total || 0)),
    },
  ],
}));

function statusColor(status) {
  if (status === 'danger') return '#d23633';
  if (status === 'warn') return '#b8741f';
  return '#0066cc';
}

function sparkBars(value) {
  const v = Number(value) || 0;
  return Array.from({ length: 12 }, (_, i) => {
    const seed = ((i + 1) * 7 + v) % 100;
    return 22 + seed * 0.7;
  });
}

function statusClass(status) {
  if (status === '未处理') return 'tag-danger';
  if (status === '处理中') return 'tag-warn';
  if (status === '已关闭') return 'tag-neutral';
  return 'tag-ok';
}

function refreshClock() {
  const now = new Date();
  updatedAt.value = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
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

    // mock returns array of summary objects (title/value/trend/status); reduce to backend-style numeric map
    if (Array.isArray(summaryRes)) {
      const map = Object.fromEntries(summaryRes.map((item) => [item.title, item]));
      summary.value = {
        deviceTotal: Number(map['设备总数']?.value || 0),
        onlineDevices: Number(map['在线设备数']?.value || 0),
        offlineDevices: Number(map['离线设备数']?.value || 0),
        todayAlarms: Number(map['今日告警数']?.value || 0),
        pendingWorkOrders: Number(map['待处理工单']?.value || 0),
      };
    } else {
      summary.value = summaryRes || summary.value;
    }

    alarmTrend.value = Array.isArray(trendRes) ? trendRes : [];
    alarmTypeStats.value = Array.isArray(alarmTypeRes) ? alarmTypeRes : [];
    workOrderStats.value = Array.isArray(workRes) ? workRes : [];
    deviceStats.value = Array.isArray(deviceRes) ? deviceRes : [];
    areaOnlineRate.value = Array.isArray(areaRes) ? areaRes : [];
    latestAlarms.value = Array.isArray(latestRes) ? latestRes : [];
    refreshClock();
  } catch (error) {
    ElMessage.error(error.message || '加载驾驶舱数据失败');
  } finally {
    loading.value = false;
  }
}

let clockTimer = null;

onMounted(() => {
  loadData();
  refreshClock();
  clockTimer = setInterval(refreshClock, 1000);
});

onBeforeUnmount(() => {
  if (clockTimer) clearInterval(clockTimer);
});
</script>

<style scoped>
.dashboard {
  gap: 24px;
}

.dashboard-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
}

.dashboard-head h2 {
  margin: 6px 0 0;
}

.dashboard-head p {
  margin: 6px 0 0;
  color: var(--lin-ink-subtle);
  font-size: 14px;
  line-height: 1.5;
  max-inline-size: 560px;
}

.dashboard-head__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.live-indicator {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 9999px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid var(--glass-border);
  backdrop-filter: saturate(180%) blur(12px);
  -webkit-backdrop-filter: saturate(180%) blur(12px);
  font-size: 12px;
  color: var(--lin-ink-muted);
  font-family: "JetBrains Mono", "SF Mono", ui-monospace, monospace;
}

.live-dot {
  width: 6px;
  height: 6px;
  border-radius: 9999px;
  background: var(--lin-success);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--lin-success) 24%, transparent);
  animation: pulse-ok 1.6s ease-in-out infinite;
}

.live-time {
  color: var(--lin-ink-subtle);
}

@keyframes pulse-ok {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.summary-cell {
  animation: rise-in 320ms var(--ease-emphasis) both;
}

.summary-cell:nth-child(2) { animation-delay: 60ms; }
.summary-cell:nth-child(3) { animation-delay: 120ms; }
.summary-cell:nth-child(4) { animation-delay: 180ms; }
.summary-cell:nth-child(5) { animation-delay: 240ms; }

.summary-cell :deep(.spotlight__inner) {
  padding: 18px 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.summary-cell__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.summary-label {
  font-size: 12px;
  color: var(--lin-ink-subtle);
  font-weight: 500;
  letter-spacing: 0.3px;
  text-transform: uppercase;
}

.summary-trend {
  font-size: 11px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 9999px;
  border: 1px solid transparent;
  font-family: "JetBrains Mono", "SF Mono", ui-monospace, monospace;
}

.summary-trend--ok {
  background: color-mix(in srgb, var(--lin-success) 12%, white);
  border-color: color-mix(in srgb, var(--lin-success) 28%, transparent);
  color: #15663b;
}

.summary-trend--warn {
  background: color-mix(in srgb, var(--lin-warn) 14%, white);
  border-color: color-mix(in srgb, var(--lin-warn) 28%, transparent);
  color: #8a5510;
}

.summary-trend--danger {
  background: color-mix(in srgb, var(--lin-danger) 12%, white);
  border-color: color-mix(in srgb, var(--lin-danger) 28%, transparent);
  color: #a8201d;
}

.summary-value {
  font-size: 30px;
  font-weight: 600;
  line-height: 1.05;
  letter-spacing: -0.8px;
  color: var(--lin-ink);
  font-variant-numeric: tabular-nums;
}

.summary-spark {
  display: flex;
  align-items: flex-end;
  gap: 3px;
  height: 28px;
  margin-top: 2px;
}

.summary-spark span {
  flex: 1;
  background: var(--bar-color, var(--lin-primary));
  opacity: 0.6;
  border-radius: 2px;
  transition: opacity var(--motion-fast) var(--ease-standard);
}

.summary-cell:hover .summary-spark span {
  opacity: 0.9;
}

.rings-panel {
  padding-bottom: 24px;
}

.ring-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  align-items: center;
}

.micro-chart {
  border-radius: 14px;
  border: 1px solid var(--glass-border);
  /* 内嵌图表也走玻璃：让潮水从图表卡片中渗过 */
  background:
    linear-gradient(125deg, rgba(255, 255, 255, 0.7), rgba(214, 232, 242, 0.55));
  backdrop-filter: saturate(180%) blur(12px);
  -webkit-backdrop-filter: saturate(180%) blur(12px);
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.micro-chart h4 {
  margin: 2px 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: var(--lin-ink);
  letter-spacing: -0.2px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.panel-head > div:first-child {
  display: flex;
  flex-direction: column;
  gap: 2px;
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
