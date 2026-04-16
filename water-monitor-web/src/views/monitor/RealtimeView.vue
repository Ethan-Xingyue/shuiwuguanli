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

    <!-- 右侧悬浮 AI 按钮 -->
    <div class="ai-fab" @click="openAiDialog">
      <el-icon :size="18"><ChatDotRound /></el-icon>
      <span>AI预警</span>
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
    <!-- AI 预警建议侧边栏 -->
    <el-drawer v-model="aiDialog.visible" title="AI 预警建议" direction="rtl" size="420px" :close-on-click-modal="false">
      <div style="padding:0 4px">
        <el-form inline style="margin-bottom:16px">
          <el-form-item label="分析条数">
            <el-input-number v-model="aiDialog.dataCount" :min="5" :max="100" style="width:120px" />
          </el-form-item>
          <el-form-item label="限定设备">
            <el-select v-model="aiDialog.deviceId" placeholder="全部设备" clearable style="width:140px">
              <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="aiDialog.loading" @click="fetchAiAdvice">开始分析</el-button>
          </el-form-item>
        </el-form>

        <div v-if="aiDialog.loading" style="text-align:center;padding:60px 0">
          <el-icon class="is-loading" :size="32"><Loading /></el-icon>
          <p style="margin-top:12px;color:#888">AI 分析中，请稍候...</p>
        </div>
        <template v-else-if="aiDialog.advice">
          <el-alert v-if="aiDialog.meta" type="info" :closable="false" style="margin-bottom:16px">
            共分析 {{ aiDialog.meta.analyzedCount }} 条数据，其中异常 {{ aiDialog.meta.abnormalCount }} 条
          </el-alert>
          <div style="line-height:1.8;font-size:14px">
            <p v-for="(para, i) in aiDialog.advice.split('\n\n')" :key="i" style="margin-bottom:12px;white-space:pre-wrap">{{ para }}</p>
          </div>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { Loading, ChatDotRound } from '@element-plus/icons-vue';
import { getDeviceOptions } from '../../api/device';
import { getMonitorRealtime, streamAiAdvice } from '../../api/monitor';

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

const aiDialog = reactive({
  visible: false,
  loading: false,
  dataCount: 20,
  deviceId: null,
  result: null,
  advice: '',
  meta: null,
  _ctrl: null,
});

function openAiDialog() {
  aiDialog.result = null;
  aiDialog.advice = '';
  aiDialog.meta = null;
  aiDialog.visible = true;
}

async function fetchAiAdvice() {
  aiDialog.loading = true;
  aiDialog.result = null;
  aiDialog.advice = '';

  let ctrl;
  ctrl = streamAiAdvice(
    { deviceId: aiDialog.deviceId || null, dataCount: aiDialog.dataCount },
    {
      onMeta(meta) { aiDialog.meta = meta; },
      onToken(token) {
        aiDialog.loading = false;
        aiDialog.advice += token;
      },
      onDone() { aiDialog.loading = false; },
      onError(e) {
        aiDialog.loading = false;
        ElMessage.error(e.message || 'AI 分析失败');
      },
    }
  );
  aiDialog._ctrl = ctrl;
}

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

.ai-fab {
  position: fixed;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  background: #67c23a;
  color: #fff;
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  border-radius: 8px 0 0 8px;
  cursor: pointer;
  font-size: 13px;
  box-shadow: -2px 0 8px rgba(0,0,0,0.15);
  z-index: 999;
  transition: background 0.2s;
  white-space: nowrap;
}

.ai-fab:hover {
  background: #529b2e;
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
