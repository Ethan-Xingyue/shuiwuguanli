<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>测点管理</h2>
        <p>支持测点分页查询、启停与增删改</p>
      </div>
      <el-button type="primary" @click="openCreate">新增测点</el-button>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="所属设备">
          <el-select v-model="query.deviceId" placeholder="全部" clearable class="field-standard">
            <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="测点名称">
          <el-input v-model="query.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="指标类型">
          <el-select v-model="query.metricType" placeholder="全部" clearable>
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否启用">
          <el-select v-model="query.enabled" placeholder="全部" clearable>
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="panel panel--table">
      <el-table :data="rows" class="data-table" stripe v-loading="loading">
        <el-table-column prop="code" label="测点编号" />
        <el-table-column prop="name" label="测点名称" />
        <el-table-column prop="device" label="所属设备" />
        <el-table-column prop="metricType" label="指标类型" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="upper" label="上限值" />
        <el-table-column prop="lower" label="下限值" />
        <el-table-column label="是否启用" width="100">
          <template #default="scope">
            <el-switch
              :model-value="Number(scope.row.enabled) === 1"
              @change="toggleEnabled(scope.row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="170">
          <template #default="scope">
            <el-button link type="primary" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" @click="remove(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑测点' : '新增测点'" width="36rem">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="6em">
        <el-form-item label="测点编号" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="测点名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属设备" prop="deviceId">
          <el-select v-model="form.deviceId" class="field-standard">
            <el-option v-for="item in deviceOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标类型" prop="metricType">
          <el-select v-model="form.metricType" class="field-standard">
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="上限" prop="upper">
          <el-input-number v-model="form.upper" :precision="4" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="下限" prop="lower">
          <el-input-number v-model="form.lower" :precision="4" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="启用" prop="enabled">
          <el-switch v-model="enabledSwitch" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getPointDeviceOptions, getPointOptions, getPointPage, addPoint, updatePoint, deletePoint } from '../../api/point';

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);
const deviceOptions = ref([]);
const pointOptionMap = ref(new Map());

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  deviceId: null,
  name: '',
  metricType: '',
  enabled: null,
});

const dialogVisible = ref(false);
const editingId = ref(null);
const formRef = ref();
const form = reactive({
  code: '',
  name: '',
  deviceId: null,
  metricType: '压力',
  unit: 'MPa',
  upper: 0.5,
  lower: 0.2,
  enabled: 1,
});

const enabledSwitch = computed({
  get: () => form.enabled === 1,
  set: (val) => {
    form.enabled = val ? 1 : 0;
  },
});

const rules = {
  code: [{ required: true, message: '请输入测点编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入测点名称', trigger: 'blur' }],
  deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  metricType: [{ required: true, message: '请选择指标类型', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  upper: [{ required: true, message: '请输入上限', trigger: 'blur' }],
  lower: [{ required: true, message: '请输入下限', trigger: 'blur' }],
};

function unitByMetric(metricType) {
  const map = {
    压力: 'MPa',
    流量: 'm3/h',
    水质: 'mg/L',
    液位: 'm',
  };
  return map[metricType] || '';
}

function resetForm() {
  editingId.value = null;
  form.code = '';
  form.name = '';
  form.deviceId = null;
  form.metricType = '压力';
  form.unit = 'MPa';
  form.upper = 0.5;
  form.lower = 0.2;
  form.enabled = 1;
}

function openCreate() {
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row) {
  const option = pointOptionMap.value.get(row.id);
  editingId.value = row.id;
  form.code = row.code;
  form.name = row.name;
  form.deviceId = option?.deviceId || null;
  form.metricType = row.metricType;
  form.unit = row.unit;
  form.upper = Number(row.upper);
  form.lower = Number(row.lower);
  form.enabled = Number(row.enabled) === 1 ? 1 : 0;
  dialogVisible.value = true;
}

async function loadOptions() {
  const [devices, points] = await Promise.all([getPointDeviceOptions(), getPointOptions()]);
  deviceOptions.value = Array.isArray(devices) ? devices : [];
  pointOptionMap.value = new Map((Array.isArray(points) ? points : []).map((item) => [item.value, item]));
}

async function load() {
  loading.value = true;
  try {
    const data = await getPointPage(query);
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载测点数据失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  load();
}

function reset() {
  query.deviceId = null;
  query.name = '';
  query.metricType = '';
  query.enabled = null;
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

async function save() {
  if (!formRef.value) {
    return;
  }
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  saving.value = true;
  try {
    const payload = {
      id: editingId.value,
      code: form.code,
      name: form.name,
      deviceId: form.deviceId,
      metricType: form.metricType,
      unit: form.unit || unitByMetric(form.metricType),
      upper: Number(form.upper),
      lower: Number(form.lower),
      enabled: form.enabled,
    };

    if (editingId.value) {
      await updatePoint(payload);
      ElMessage.success('测点已更新');
    } else {
      await addPoint(payload);
      ElMessage.success('测点已新增');
    }
    dialogVisible.value = false;
    await loadOptions();
    load();
  } catch (error) {
    ElMessage.error(error.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function toggleEnabled(row, enabled) {
  try {
    const option = pointOptionMap.value.get(row.id);
    await updatePoint({
      id: row.id,
      code: row.code,
      name: row.name,
      deviceId: option?.deviceId || null,
      metricType: row.metricType,
      unit: row.unit,
      upper: Number(row.upper),
      lower: Number(row.lower),
      enabled: enabled ? 1 : 0,
    });
    row.enabled = enabled ? 1 : 0;
    ElMessage.success('状态已更新');
  } catch (error) {
    ElMessage.error(error.message || '更新失败');
    row.enabled = Number(row.enabled) === 1 ? 1 : 0;
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除测点 ${row.name} 吗？`, '删除确认', { type: 'warning' });
    await deletePoint(row.id);
    ElMessage.success('测点已删除');
    if (rows.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1;
    }
    await loadOptions();
    load();
  } catch (_error) {
    // Ignore cancellation.
  }
}

onMounted(async () => {
  await loadOptions();
  load();
});
</script>

<style scoped>
.table-footer {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
