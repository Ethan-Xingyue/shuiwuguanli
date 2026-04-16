<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>设备管理</h2>
        <p>按设备名称、类型、区域和状态进行查询与维护</p>
      </div>
      <el-button type="primary" @click="openCreate">新增设备</el-button>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="设备名称">
          <el-input v-model="query.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="设备类型">
          <el-select v-model="query.type" placeholder="全部" clearable>
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域">
          <el-input v-model="query.area" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="在线" value="online" />
            <el-option label="离线" value="offline" />
            <el-option label="故障" value="fault" />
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
        <el-table-column prop="code" label="设备编号" />
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="type" label="设备类型" />
        <el-table-column prop="area" label="所属区域" />
        <el-table-column prop="address" label="安装位置" />
        <el-table-column label="状态">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ statusText(scope.row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" fixed="right" width="220">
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑设备' : '新增设备'" width="36rem">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="6em">
        <el-form-item label="设备编号" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="设备名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="设备类型" prop="type">
          <el-select v-model="form.type" class="field-standard">
            <el-option label="压力" value="压力" />
            <el-option label="流量" value="流量" />
            <el-option label="水质" value="水质" />
            <el-option label="液位" value="液位" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域" prop="area">
          <el-input v-model="form.area" />
        </el-form-item>
        <el-form-item label="安装位置" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" class="field-standard">
            <el-option label="在线" value="online" />
            <el-option label="离线" value="offline" />
            <el-option label="故障" value="fault" />
          </el-select>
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
import { reactive, ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { addDevice, deleteDevice, getDevicePage, updateDevice } from '../../api/device';

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  type: '',
  area: '',
  status: '',
});

const dialogVisible = ref(false);
const editingId = ref(null);
const formRef = ref();
const form = reactive({
  code: '',
  name: '',
  type: '压力',
  area: '',
  address: '',
  status: 'online',
  remark: '',
});

const rules = {
  code: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择设备类型', trigger: 'change' }],
  area: [{ required: true, message: '请输入区域', trigger: 'blur' }],
  address: [{ required: true, message: '请输入安装位置', trigger: 'blur' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }],
};

function statusClass(status) {
  return {
    online: 'tag-ok',
    offline: 'tag-neutral',
    fault: 'tag-danger',
  }[status] || 'tag-neutral';
}

function statusText(status) {
  return {
    online: '在线',
    offline: '离线',
    fault: '故障',
  }[status] || status;
}

function resetForm() {
  editingId.value = null;
  form.code = '';
  form.name = '';
  form.type = '压力';
  form.area = '';
  form.address = '';
  form.status = 'online';
  form.remark = '';
}

function openCreate() {
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  form.code = row.code;
  form.name = row.name;
  form.type = row.type;
  form.area = row.area;
  form.address = row.address;
  form.status = row.status;
  form.remark = row.remark || '';
  dialogVisible.value = true;
}

async function load() {
  loading.value = true;
  try {
    const data = await getDevicePage(query);
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载设备数据失败');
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
  query.area = '';
  query.status = '';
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
      type: form.type,
      area: form.area,
      address: form.address,
      status: form.status,
      remark: form.remark,
    };

    if (editingId.value) {
      await updateDevice(payload);
      ElMessage.success('设备已更新');
    } else {
      await addDevice(payload);
      ElMessage.success('设备已新增');
    }

    dialogVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除设备 ${row.name} 吗？`, '删除确认', { type: 'warning' });
    await deleteDevice(row.id);
    ElMessage.success('设备已删除');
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

<style scoped>
.table-footer {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
