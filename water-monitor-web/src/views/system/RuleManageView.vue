<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>告警规则管理</h2>
        <p>维护阈值 / 突变 / 冻结 / 离线规则</p>
      </div>
      <el-button type="primary" @click="openCreate">新增规则</el-button>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="规则名称">
          <el-input v-model="query.name" clearable />
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="query.type" clearable class="field-compact">
            <el-option label="threshold" value="threshold" />
            <el-option label="mutation" value="mutation" />
            <el-option label="freeze" value="freeze" />
            <el-option label="offline" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标">
          <el-select v-model="query.metric" clearable class="field-compact">
            <el-option label="全部" value="全部" />
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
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
        <el-table-column prop="name" label="规则名称" />
        <el-table-column prop="type" label="规则类型" />
        <el-table-column prop="metric" label="适用指标" />
        <el-table-column prop="threshold" label="阈值参数" />
        <el-table-column label="是否启用" width="110">
          <template #default="scope">
            <el-switch :model-value="Number(scope.row.enabled) === 1" @change="toggle(scope.row, $event)" />
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="170">
          <template #default="scope">
            <el-button type="primary" link @click="openEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="remove(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑规则' : '新增规则'" width="34rem">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="6em">
        <el-form-item label="规则名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="规则类型" prop="type">
          <el-select v-model="form.type" class="field-standard">
            <el-option label="threshold" value="threshold" />
            <el-option label="mutation" value="mutation" />
            <el-option label="freeze" value="freeze" />
            <el-option label="offline" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="适用指标" prop="metric">
          <el-select v-model="form.metric" class="field-standard">
            <el-option label="全部" value="全部" />
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="阈值" prop="threshold">
          <el-input-number v-model="form.threshold" :precision="4" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="enabledSwitch" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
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
import { addRule, deleteRule, getRulePage, updateRule } from '../../api/system';

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  type: '',
  metric: '',
  enabled: null,
});

const dialogVisible = ref(false);
const editingId = ref(null);
const formRef = ref();
const form = reactive({
  name: '',
  type: 'threshold',
  metric: '全部',
  threshold: 10,
  enabled: 1,
  remark: '',
});

const enabledSwitch = computed({
  get: () => form.enabled === 1,
  set: (val) => {
    form.enabled = val ? 1 : 0;
  },
});

const rules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  metric: [{ required: true, message: '请选择适用指标', trigger: 'change' }],
  threshold: [{ required: true, message: '请输入阈值', trigger: 'blur' }],
};

async function load() {
  loading.value = true;
  try {
    const data = await getRulePage(query);
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载规则失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  load();
}

function reset() {
  query.name = '';
  query.type = '';
  query.metric = '';
  query.enabled = null;
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

function resetForm() {
  editingId.value = null;
  form.name = '';
  form.type = 'threshold';
  form.metric = '全部';
  form.threshold = 10;
  form.enabled = 1;
  form.remark = '';
}

function openCreate() {
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  form.name = row.name;
  form.type = row.type;
  form.metric = row.metric;
  form.threshold = Number(row.threshold);
  form.enabled = Number(row.enabled) === 1 ? 1 : 0;
  form.remark = row.remark || '';
  dialogVisible.value = true;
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
      name: form.name,
      type: form.type,
      metric: form.metric,
      threshold: Number(form.threshold),
      enabled: form.enabled,
      remark: form.remark,
    };

    if (editingId.value) {
      await updateRule(payload);
      ElMessage.success('规则已更新');
    } else {
      await addRule(payload);
      ElMessage.success('规则已新增');
    }
    dialogVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function toggle(row, enabled) {
  try {
    await updateRule({
      id: row.id,
      name: row.name,
      type: row.type,
      metric: row.metric,
      threshold: Number(row.threshold),
      enabled: enabled ? 1 : 0,
      remark: row.remark,
    });
    row.enabled = enabled ? 1 : 0;
    ElMessage.success('状态已更新');
  } catch (error) {
    ElMessage.error(error.message || '更新失败');
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除规则 ${row.name} 吗？`, '删除确认', { type: 'warning' });
    await deleteRule(row.id);
    ElMessage.success('规则已删除');
    if (rows.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1;
    }
    load();
  } catch (_error) {
    // Ignore cancellation.
  }
}

onMounted(() => {
  load();
});
</script>
