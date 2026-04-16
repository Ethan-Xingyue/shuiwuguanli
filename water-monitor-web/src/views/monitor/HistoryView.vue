<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>历史数据</h2>
        <p>按设备、测点、时间范围查询并展示折线图</p>
      </div>
      <el-space>
        <el-button type="primary" :loading="loading" @click="search">查询</el-button>
      </el-space>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="设备">
          <el-select v-model="query.deviceId" placeholder="请选择" class="field-standard" clearable>
            <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="测点">
          <el-select v-model="query.pointId" placeholder="请选择" class="field-compact" clearable>
            <el-option v-for="item in pointOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="query.range"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>

      <el-space>
        <el-button size="small" @click="setQuickRange(1)">近 1 小时</el-button>
        <el-button size="small" @click="setQuickRange(24)">近 24 小时</el-button>
        <el-button size="small" @click="setQuickRange(24 * 7)">近 7 天</el-button>
      </el-space>
    </section>

    <section class="panel">
      <div class="panel-head">
        <h3>历史曲线</h3>
        <span class="info-muted">含上下限参考线与异常点标注</span>
      </div>
      <EChartBox :option="historyOption" size="large" />
    </section>

    <section class="panel panel--table">
      <el-table :data="detailRows" class="data-table" stripe v-loading="loading">
        <el-table-column type="index" label="序号" />
        <el-table-column prop="time" label="采集时间" />
        <el-table-column prop="value" label="指标值" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <span :class="scope.row.status === '异常' ? 'tag-danger' : 'tag-ok'">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="query.pageSize"
          :current-page="query.pageNum"
          @current-change="changePage"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import EChartBox from '../../components/EChartBox.vue';
import { getDeviceOptions } from '../../api/device';
import { getMonitorHistory } from '../../api/monitor';
import { getPointOptions } from '../../api/point';

const loading = ref(false);
const total = ref(0);
const detailRows = ref([]);
const deviceOptions = ref([]);
const pointOptions = ref([]);

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  deviceId: null,
  pointId: null,
  range: [],
});

const historyOption = computed(() => {
  const sortedRows = [...detailRows.value].reverse();
  const values = sortedRows.map((item) => Number(item.value));
  const times = sortedRows.map((item) => item.time);
  const upper = sortedRows.length ? Number(sortedRows[0].upper || 0) : null;
  const lower = sortedRows.length ? Number(sortedRows[0].lower || 0) : null;

  const markLineData = [];
  if (upper) {
    markLineData.push({ yAxis: upper, name: '上限' });
  }
  if (lower || lower === 0) {
    markLineData.push({ yAxis: lower, name: '下限' });
  }

  return {
    tooltip: { trigger: 'axis' },
    grid: {
      left: 38,
      right: 24,
      top: 24,
      bottom: 28,
    },
    xAxis: {
      type: 'category',
      data: times,
      axisLabel: {
        formatter: (val) => (val.length > 16 ? val.slice(5, 16) : val),
      },
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: { color: '#ecf2fa' },
      },
    },
    series: [
      {
        type: 'line',
        smooth: true,
        data: values,
        symbolSize: 8,
        itemStyle: {
          color: '#2f8fe0',
        },
        lineStyle: {
          color: '#2f8fe0',
          width: 3,
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(47, 143, 224, 0.25)' },
            { offset: 1, color: 'rgba(47, 143, 224, 0.03)' },
          ]),
        },
        markLine: {
          silent: true,
          lineStyle: {
            type: 'dashed',
          },
          data: markLineData,
        },
      },
    ],
  };
});

function formatDate(date) {
  const d = new Date(date);
  const y = d.getFullYear();
  const m = `${d.getMonth() + 1}`.padStart(2, '0');
  const day = `${d.getDate()}`.padStart(2, '0');
  const h = `${d.getHours()}`.padStart(2, '0');
  const min = `${d.getMinutes()}`.padStart(2, '0');
  const s = `${d.getSeconds()}`.padStart(2, '0');
  return `${y}-${m}-${day} ${h}:${min}:${s}`;
}

function setQuickRange(hours) {
  const end = new Date();
  const start = new Date(end.getTime() - hours * 60 * 60 * 1000);
  query.range = [formatDate(start), formatDate(end)];
  search();
}

async function loadDeviceOptions() {
  const data = await getDeviceOptions();
  deviceOptions.value = Array.isArray(data) ? data : [];
}

async function loadPointOptions() {
  const data = await getPointOptions({ deviceId: query.deviceId || undefined });
  pointOptions.value = Array.isArray(data) ? data : [];
}

async function loadHistory() {
  loading.value = true;
  try {
    const params = {
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      deviceId: query.deviceId || undefined,
      pointId: query.pointId || undefined,
      startTime: query.range?.[0] || undefined,
      endTime: query.range?.[1] || undefined,
    };
    const data = await getMonitorHistory(params);
    detailRows.value = (data.records || []).map((item) => ({
      ...item,
      time: item.time,
      upper: item.upper,
      lower: item.lower,
    }));
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载历史数据失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  loadHistory();
}

function changePage(page) {
  query.pageNum = page;
  loadHistory();
}

watch(
  () => query.deviceId,
  async () => {
    query.pointId = null;
    await loadPointOptions();
  },
);

onMounted(async () => {
  try {
    await loadDeviceOptions();
    await loadPointOptions();
    setQuickRange(24);
  } catch (error) {
    ElMessage.error(error.message || '初始化失败');
  }
});
</script>

<style scoped>
.table-footer {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
