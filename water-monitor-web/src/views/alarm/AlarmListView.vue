<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>告警管理</h2>
        <p>支持状态筛选、确认、关闭和转工单</p>
      </div>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="告警编号">
          <el-input v-model="query.code" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="query.deviceName" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="告警类型">
          <el-select v-model="query.alarmType" placeholder="全部" clearable>
            <el-option label="越上限" value="越上限" />
            <el-option label="低于下限" value="低于下限" />
            <el-option label="突变" value="突变" />
            <el-option label="冻结" value="冻结" />
            <el-option label="离线" value="离线" />
          </el-select>
        </el-form-item>
        <el-form-item label="告警级别">
          <el-select v-model="query.level" placeholder="全部" clearable>
            <el-option label="高" value="高" />
            <el-option label="中" value="中" />
            <el-option label="低" value="低" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="未处理" value="未处理" />
            <el-option label="已确认" value="已确认" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已关闭" value="已关闭" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-space wrap>
        <el-tag
          v-for="item in quickFilters"
          :key="item.key"
          :type="item.key === activeStatus ? 'primary' : 'info'"
          effect="plain"
          class="quick-tag"
          @click="pickStatus(item.key)"
        >
          {{ item.label }}（{{ item.count }}）
        </el-tag>
      </el-space>
    </section>

    <section class="panel panel--table">
      <el-table :data="rows" class="data-table" stripe v-loading="loading">
        <el-table-column prop="code" label="告警编号" width="150" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="pointName" label="测点名称" />
        <el-table-column prop="alarmType" label="告警类型" />
        <el-table-column prop="level" label="级别" width="70">
          <template #default="scope">
            <span :class="scope.row.level === '高' ? 'tag-danger' : 'tag-warn'">{{ scope.row.level }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="告警内容" min-width="220" />
        <el-table-column prop="alarmTime" label="告警时间" width="170" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="260">
          <template #default="scope">
            <div class="action-row">
              <el-button link type="primary" @click="viewDetail(scope.row)">详情</el-button>
              <el-button link type="primary" v-if="scope.row.status === '未处理'" @click="doConfirm(scope.row)">确认</el-button>
              <el-button link type="danger" v-if="scope.row.status !== '已关闭'" @click="doClose(scope.row)">关闭</el-button>
              <el-button link type="success" @click="openWorkOrder(scope.row)">转工单</el-button>
            </div>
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

    <el-dialog v-model="workDialog" title="告警转工单" width="34rem">
      <el-form ref="workFormRef" :model="workForm" :rules="workRules" label-width="6em">
        <el-form-item label="工单标题" prop="title">
          <el-input v-model="workForm.title" />
        </el-form-item>
        <el-form-item label="工单内容" prop="content">
          <el-input v-model="workForm.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="处理人" prop="assigneeId">
          <el-select v-model="workForm.assigneeId" class="field-standard">
            <el-option v-for="user in userOptions" :key="user.value" :label="user.label" :value="user.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="workDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitWorkOrder">确认转工单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { alarmToWorkOrder, closeAlarm, confirmAlarm, getAlarmDetail, getAlarmPage } from '../../api/alarm';
import { getUserOptions } from '../../api/system';

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);
const activeStatus = ref('all');

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  code: '',
  deviceName: '',
  alarmType: '',
  level: '',
  status: '',
});

const quickFilters = computed(() => {
  const counters = {
    all: total.value,
    pending: 0,
    confirmed: 0,
    processing: 0,
    closed: 0,
  };

  rows.value.forEach((item) => {
    if (item.status === '未处理') {
      counters.pending += 1;
    } else if (item.status === '已确认') {
      counters.confirmed += 1;
    } else if (item.status === '处理中') {
      counters.processing += 1;
    } else if (item.status === '已关闭') {
      counters.closed += 1;
    }
  });

  return [
    { key: 'all', label: '全部', count: counters.all },
    { key: 'pending', label: '未处理', count: counters.pending },
    { key: 'confirmed', label: '已确认', count: counters.confirmed },
    { key: 'processing', label: '处理中', count: counters.processing },
    { key: 'closed', label: '已关闭', count: counters.closed },
  ];
});

const workDialog = ref(false);
const workFormRef = ref();
const currentAlarmId = ref(null);
const userOptions = ref([]);
const workForm = reactive({
  title: '',
  content: '',
  assigneeId: null,
});

const workRules = {
  title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入工单内容', trigger: 'blur' }],
  assigneeId: [{ required: true, message: '请选择处理人', trigger: 'change' }],
};

function statusClass(status) {
  if (status === '未处理') {
    return 'tag-danger';
  }

  if (status === '处理中') {
    return 'tag-warn';
  }

  if (status === '已确认') {
    return 'tag-ok';
  }

  return 'tag-neutral';
}

async function load() {
  loading.value = true;
  try {
    const data = await getAlarmPage(query);
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载告警数据失败');
  } finally {
    loading.value = false;
  }
}

function pickStatus(key) {
  activeStatus.value = key;
  const map = {
    all: '',
    pending: '未处理',
    confirmed: '已确认',
    processing: '处理中',
    closed: '已关闭',
  };
  query.status = map[key];
  search();
}

function search() {
  query.pageNum = 1;
  load();
}

function reset() {
  query.code = '';
  query.deviceName = '';
  query.alarmType = '';
  query.level = '';
  query.status = '';
  activeStatus.value = 'all';
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

async function doConfirm(row) {
  try {
    await confirmAlarm(row.id);
    ElMessage.success('告警已确认');
    load();
  } catch (error) {
    ElMessage.error(error.message || '确认失败');
  }
}

async function doClose(row) {
  try {
    await ElMessageBox.confirm(`确认关闭告警 ${row.code} 吗？`, '关闭确认', { type: 'warning' });
    await closeAlarm(row.id);
    ElMessage.success('告警已关闭');
    load();
  } catch (_error) {
    // Ignore cancellation.
  }
}

async function viewDetail(row) {
  try {
    const detail = await getAlarmDetail(row.id);
    await ElMessageBox.alert(
      `编号：${detail.code}\n设备：${detail.deviceName || '-'}\n测点：${detail.pointName || '-'}\n类型：${detail.alarmType}\n内容：${detail.content}\n状态：${detail.status}`,
      '告警详情',
      { confirmButtonText: '关闭' },
    );
  } catch (error) {
    ElMessage.error(error.message || '获取详情失败');
  }
}

function resetWorkForm() {
  workForm.title = '';
  workForm.content = '';
  workForm.assigneeId = null;
}

async function openWorkOrder(row) {
  currentAlarmId.value = row.id;
  resetWorkForm();
  workForm.title = `${row.deviceName} 告警处理`;
  workForm.content = row.content || '';
  if (!userOptions.value.length) {
    try {
      const data = await getUserOptions();
      userOptions.value = Array.isArray(data) ? data : [];
    } catch (_error) {
      userOptions.value = [];
    }
  }
  workDialog.value = true;
}

async function submitWorkOrder() {
  if (!workFormRef.value || !currentAlarmId.value) {
    return;
  }

  const valid = await workFormRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  saving.value = true;
  try {
    await alarmToWorkOrder(currentAlarmId.value, {
      title: workForm.title,
      content: workForm.content,
      assigneeId: workForm.assigneeId,
    });
    ElMessage.success('已转为工单');
    workDialog.value = false;
    load();
  } catch (error) {
    ElMessage.error(error.message || '转工单失败');
  } finally {
    saving.value = false;
  }
}

onMounted(() => {
  load();
});
</script>
