<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>用户管理</h2>
        <p>支持用户分页、状态管理与密码重置</p>
      </div>
      <el-button type="primary" @click="openCreate">新增用户</el-button>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="query.name" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" clearable class="field-compact">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.label" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable class="field-compact">
            <el-option label="启用" value="启用" />
            <el-option label="禁用" value="禁用" />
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
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="name" label="真实姓名" />
        <el-table-column prop="role" label="角色" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-switch :model-value="scope.row.status === '启用'" @change="toggleStatus(scope.row, $event)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" fixed="right" width="230">
          <template #default="scope">
            <el-button link type="primary" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="warning" @click="resetPassword(scope.row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="34rem">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="6em">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" class="field-standard">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item :label="editingId ? '新密码' : '密码'" :required="!editingId">
          <el-input v-model="form.password" show-password placeholder="留空则不修改" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="statusSwitch" />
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
import {
  addUser,
  deleteUser,
  getRoleOptions,
  getUserPage,
  resetUserPassword,
  updateUser,
} from '../../api/system';

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);
const roleOptions = ref([]);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  name: '',
  role: '',
  status: '',
});

const dialogVisible = ref(false);
const editingId = ref(null);
const formRef = ref();
const form = reactive({
  username: '',
  name: '',
  roleId: null,
  password: '',
  status: 1,
});

const statusSwitch = computed({
  get: () => form.status === 1,
  set: (val) => {
    form.status = val ? 1 : 0;
  },
});

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  name: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }],
};

const roleMap = computed(() => {
  const map = new Map();
  roleOptions.value.forEach((item) => {
    map.set(item.label, item.value);
  });
  return map;
});

async function loadRoles() {
  const data = await getRoleOptions();
  roleOptions.value = Array.isArray(data) ? data : [];
}

async function load() {
  loading.value = true;
  try {
    const data = await getUserPage(query);
    rows.value = (data.records || []).map((item) => ({
      ...item,
      status: Number(item.status) === 1 ? '启用' : '禁用',
    }));
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载用户失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  load();
}

function reset() {
  query.username = '';
  query.name = '';
  query.role = '';
  query.status = '';
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

function resetForm() {
  editingId.value = null;
  form.username = '';
  form.name = '';
  form.roleId = roleOptions.value[0]?.value || null;
  form.password = '';
  form.status = 1;
}

function openCreate() {
  resetForm();
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  form.username = row.username;
  form.name = row.name;
  form.roleId = roleMap.value.get(row.role) || roleOptions.value[0]?.value || null;
  form.password = '';
  form.status = row.status === '启用' ? 1 : 0;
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
  if (!editingId.value && !form.password) {
    ElMessage.warning('新增用户必须输入密码');
    return;
  }

  saving.value = true;
  try {
    const payload = {
      id: editingId.value,
      username: form.username,
      name: form.name,
      roleId: form.roleId,
      status: form.status,
      password: form.password || undefined,
    };

    if (editingId.value) {
      await updateUser(payload);
      ElMessage.success('用户已更新');
    } else {
      await addUser(payload);
      ElMessage.success('用户已新增');
    }
    dialogVisible.value = false;
    load();
  } catch (error) {
    ElMessage.error(error.message || '保存失败');
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(row, enabled) {
  try {
    await updateUser({
      id: row.id,
      username: row.username,
      name: row.name,
      roleId: roleMap.value.get(row.role),
      status: enabled ? 1 : 0,
    });
    row.status = enabled ? '启用' : '禁用';
    ElMessage.success('状态已更新');
  } catch (error) {
    ElMessage.error(error.message || '更新状态失败');
    row.status = enabled ? '禁用' : '启用';
  }
}

async function resetPassword(row) {
  try {
    const result = await ElMessageBox.prompt('请输入新密码（至少6位）', `重置 ${row.username} 密码`, {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPattern: /^.{6,}$/,
      inputErrorMessage: '密码长度不能少于6位',
    });
    await resetUserPassword({ id: row.id, newPassword: result.value });
    ElMessage.success('密码重置成功');
  } catch (_error) {
    // Ignore cancellation.
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除用户 ${row.username} 吗？`, '删除确认', { type: 'warning' });
    await deleteUser(row.id);
    ElMessage.success('用户已删除');
    if (rows.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1;
    }
    load();
  } catch (_error) {
    // Ignore cancellation.
  }
}

onMounted(async () => {
  try {
    await loadRoles();
    await load();
  } catch (error) {
    ElMessage.error(error.message || '初始化失败');
  }
});
</script>
