<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>实时监控</h2>
        <p>支持区域与设备筛选，异常行高亮，支持自动刷新</p>
      </div>
      <el-space>
        <el-button type="primary" :loading="loading" @click="load">手动刷新</el-button>
      </el-space>
    </div>

    <section class="panel panel--glass">
      <el-form :model="filter" inline class="filter-form">
        <el-form-item label="所属区域">
          <el-select v-model="filter.area" placeholder="全部" clearable>
            <el-option v-for="area in areaOptions" :key="area" :label="area" :value="area" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称">
          <el-select v-model="filter.deviceName" placeholder="全部" clearable>
            <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标类型">
          <el-select v-model="filter.metricType" placeholder="全部" clearable>
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动刷新">
          <el-switch v-model="filter.autoRefresh" />
        </el-form-item>
        <el-form-item label="刷新间隔">
          <el-select v-model="filter.interval" placeholder="10s" :disabled="!filter.autoRefresh">
            <el-option label="5s" value="5000" />
            <el-option label="10s" value="10000" />
            <el-option label="30s" value="30000" />
          </el-select>
        </el-form-item>
      </el-form>
    </section>

    <section class="kpi-grid">
      <article v-for="item in realtimeKpis" :key="item.label" class="panel">
        <div class="kpi-head">
          <strong>{{ item.label }}</strong>
          <span class="tag-warn">异常 {{ item.abnormal }}</span>
        </div>
        <div class="metric-value">{{ item.value }}</div>
        <p class="info-muted">最大值 {{ item.max }} / 最小值 {{ item.min }}</p>
      </article>
    </section>

    <section class="panel panel--table">
      <el-table :data="realtimeRows" class="data-table" :row-class-name="rowClass" v-loading="loading">
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="pointName" label="测点名称" />
        <el-table-column prop="metricType" label="指标类型" />
        <el-table-column prop="value" label="当前值" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="upper" label="上限值" />
        <el-table-column prop="lower" label="下限值" />
        <el-table-column prop="collectTime" label="采集时间" />
        <el-table-column label="状态">
          <template #default="scope">
            <span :class="scope.row.status === 'abnormal' ? 'tag-danger' : 'tag-ok'">{{ scope.row.status === 'abnormal' ? '异常' : '正常' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { getDeviceOptions } from '../../api/device';
import { getMonitorRealtime } from '../../api/monitor';

const loading = ref(false);
const realtimeRows = ref([]);
const realtimeKpis = ref([]);
const deviceOptions = ref([]);
let timer = null;

const filter = reactive({
  area: '',
  deviceName: '',
  metricType: '',
  autoRefresh: true,
  interval: '10000',
});

const areaOptions = ['东城区', '西城区', '南城区', '北城区', '开发区'];

function rowClass({ row }) {
  return row.status === 'abnormal' ? 'abnormal-row' : '';
}

function resetTimer() {
  if (timer) {
    clearInterval(timer);
    timer = null;
  }
  if (filter.autoRefresh) {
    timer = setInterval(() => {
      load();
    }, Number(filter.interval));
  }
}

async function load() {
  loading.value = true;
  try {
    const data = await getMonitorRealtime({
      area: filter.area,
      deviceName: filter.deviceName,
      metricType: filter.metricType,
    });
    realtimeRows.value = data.rows || [];
    realtimeKpis.value = data.kpis || [];
  } catch (error) {
    ElMessage.error(error.message || '加载实时数据失败');
  } finally {
    loading.value = false;
  }
}

async function loadDeviceOptions() {
  try {
    const data = await getDeviceOptions();
    deviceOptions.value = Array.isArray(data) ? data : [];
  } catch (_error) {
    deviceOptions.value = [];
  }
}

watch(
  () => [filter.autoRefresh, filter.interval],
  () => {
    resetTimer();
  },
);

watch(
  () => [filter.area, filter.deviceName, filter.metricType],
  () => {
    load();
  },
);

onMounted(async () => {
  await loadDeviceOptions();
  await load();
  resetTimer();
});

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer);
  }
});
</script>

<style scoped>
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.kpi-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

:deep(.abnormal-row) {
  --el-table-tr-bg-color: #fff4f4;
}

@media (max-width: 68.75rem) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 47.5rem) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}
</style>
