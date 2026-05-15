<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>工单管理</h2>
        <p>支持派单、接单、完成、关闭全流程</p>
      </div>
      <el-radio-group v-model="scope" size="default" @change="onScopeChange">
        <el-radio-button label="all">全部工单</el-radio-button>
        <el-radio-button label="mine">
          我的工单
          <span v-if="myCount > 0" class="scope-badge">{{ myCount }}</span>
        </el-radio-button>
      </el-radio-group>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="工单编号">
          <el-input v-model="query.code" clearable />
        </el-form-item>
        <el-form-item label="工单标题">
          <el-input v-model="query.title" clearable />
        </el-form-item>
        <el-form-item label="处理人">
          <el-input v-model="query.assignee" clearable class="field-compact" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable class="field-compact">
            <el-option label="待处理" value="待处理" />
            <el-option label="已派单" value="已派单" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已完成" value="已完成" />
            <el-option label="已关闭" value="已关闭" />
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
        <el-table-column prop="code" label="工单编号" width="150" />
        <el-table-column prop="title" label="工单标题" min-width="220" />
        <el-table-column prop="sourceAlarm" label="来源告警编号" width="160" />
        <el-table-column prop="assignee" label="处理人" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column prop="finishTime" label="完成时间" width="170" />
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="scope">
            <el-button link type="primary" @click="viewDetail(scope.row)">详情</el-button>
            <el-button link type="primary" v-if="scope.row.status === '待处理'" @click="openAssign(scope.row)">派单</el-button>
            <el-button link type="success" v-if="scope.row.status === '已派单'" @click="doAccept(scope.row)">接单</el-button>
            <el-button link type="warning" v-if="scope.row.status === '处理中'" @click="doFinish(scope.row)">完成</el-button>
            <el-button link type="danger" v-if="scope.row.status !== '已关闭'" @click="doClose(scope.row)">关闭</el-button>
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

    <el-dialog v-model="assignDialog" title="工单派单" width="30rem">
      <el-form ref="assignFormRef" :model="assignForm" :rules="assignRules" label-width="6em">
        <el-form-item label="处理人" prop="assigneeId">
          <el-select v-model="assignForm.assigneeId" class="field-standard">
            <el-option v-for="item in userOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAssign">确认派单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  acceptWorkOrder,
  assignWorkOrder,
  closeWorkOrder,
  finishWorkOrder,
  getWorkOrderDetail,
  getWorkOrderPage,
} from '../../api/workorder';
import { getUserOptions } from '../../api/system';
import { useUserStore } from '../../store/user';

const userStore = useUserStore();

const loading = ref(false);
const saving = ref(false);
const rows = ref([]);
const total = ref(0);
const myCount = ref(0);

// operator 角色默认进"我的工单"
const scope = ref(userStore.profile.role === 'operator' ? 'mine' : 'all');

const currentUsername = computed(() => userStore.profile.username);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  code: '',
  title: '',
  assignee: '',
  status: '',
});

function buildQuery() {
  const q = { ...query };
  if (scope.value === 'mine' && currentUsername.value) {
    q.mine = currentUsername.value;
  }
  return q;
}

function onScopeChange() {
  query.pageNum = 1;
  load();
}

async function refreshMyCount() {
  if (!currentUsername.value) {
    myCount.value = 0;
    return;
  }
  try {
    const data = await getWorkOrderPage({
      pageNum: 1,
      pageSize: 99,
      mine: currentUsername.value,
    });
    myCount.value = Number(data.total || 0);
  } catch {
    myCount.value = 0;
  }
}

const userOptions = ref([]);
const assignDialog = ref(false);
const assignFormRef = ref();
const currentId = ref(null);
const assignForm = reactive({ assigneeId: null });

const assignRules = {
  assigneeId: [{ required: true, message: '请选择处理人', trigger: 'change' }],
};

function statusClass(status) {
  if (status === '待处理' || status === '处理中') {
    return 'tag-warn';
  }

  if (status === '已完成') {
    return 'tag-ok';
  }

  if (status === '已关闭') {
    return 'tag-neutral';
  }

  return 'tag-danger';
}

async function load() {
  loading.value = true;
  try {
    const data = await getWorkOrderPage(buildQuery());
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
    refreshMyCount();
  } catch (error) {
    ElMessage.error(error.message || '加载工单失败');
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  load();
}

function reset() {
  query.code = '';
  query.title = '';
  query.assignee = '';
  query.status = '';
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

async function ensureUsers() {
  if (userOptions.value.length) {
    return;
  }
  try {
    const data = await getUserOptions();
    userOptions.value = Array.isArray(data) ? data : [];
  } catch (_error) {
    userOptions.value = [];
  }
}

async function viewDetail(row) {
  try {
    const detail = await getWorkOrderDetail(row.id);
    await ElMessageBox.alert(
      `编号：${detail.code}\n标题：${detail.title}\n处理人ID：${detail.assigneeId || '-'}\n状态：${detail.status}\n内容：${detail.content || '-'}\n处理结果：${detail.handleResult || '-'}`,
      '工单详情',
      { confirmButtonText: '关闭' },
    );
  } catch (error) {
    ElMessage.error(error.message || '获取详情失败');
  }
}

async function openAssign(row) {
  await ensureUsers();
  currentId.value = row.id;
  assignForm.assigneeId = null;
  assignDialog.value = true;
}

async function submitAssign() {
  if (!assignFormRef.value || !currentId.value) {
    return;
  }
  const valid = await assignFormRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    await assignWorkOrder(currentId.value, { assigneeId: assignForm.assigneeId });
    const target = userOptions.value.find((u) => u.value === assignForm.assigneeId);
    ElMessage.success(`派单成功 · 已通知 ${target?.label || '处理人'}`);
    assignDialog.value = false;
    load();
  } catch (error) {
    ElMessage.error(error.message || '派单失败');
  } finally {
    saving.value = false;
  }
}

async function doAccept(row) {
  try {
    await acceptWorkOrder(row.id);
    ElMessage.success('接单成功');
    load();
  } catch (error) {
    ElMessage.error(error.message || '接单失败');
  }
}

async function doFinish(row) {
  try {
    const result = await ElMessageBox.prompt('请输入处理结果', '完成工单', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '处理结果不能为空',
    });
    await finishWorkOrder(row.id, { handleResult: result.value });
    ElMessage.success('工单已完成');
    load();
  } catch (_error) {
    // Ignore cancellation.
  }
}

async function doClose(row) {
  try {
    await ElMessageBox.confirm(`确认关闭工单 ${row.code} 吗？`, '关闭确认', { type: 'warning' });
    await closeWorkOrder(row.id);
    ElMessage.success('工单已关闭');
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
.scope-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-left: 6px;
  min-width: 18px;
  height: 16px;
  padding: 0 5px;
  border-radius: 9999px;
  background: var(--lin-primary);
  color: #ffffff;
  font-size: 11px;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}
</style>
