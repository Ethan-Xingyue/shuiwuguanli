<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>历史通知</h2>
        <p>集中查询系统内历史通知，支持按类型、状态和关键词筛选。</p>
      </div>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="通知类型">
          <el-select v-model="query.noticeType" clearable class="field-compact">
            <el-option label="告警通知" value="alarm" />
            <el-option label="工单通知" value="workorder" />
            <el-option label="系统通知" value="system" />
          </el-select>
        </el-form-item>
        <el-form-item label="阅读状态">
          <el-select v-model="query.readFlag" clearable class="field-compact">
            <el-option label="未读" :value="0" />
            <el-option label="已读" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model.trim="query.keyword"
            clearable
            placeholder="标题或内容关键字"
            class="field-wide"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
          <el-button :disabled="markingAll || unreadCount === 0" :loading="markingAll" @click="readAll">
            全部已读
          </el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="panel panel--table">
      <div class="panel-head">
        <h3>通知列表</h3>
        <span class="info-muted">未读 {{ unreadCount }} 条</span>
      </div>

      <el-table :data="rows" class="data-table" stripe v-loading="loading">
        <el-table-column prop="title" label="通知标题" min-width="220" />
        <el-table-column label="类型" width="110">
          <template #default="scope">
            <span :class="typeClass(scope.row.noticeType)">{{ typeLabel(scope.row.noticeType) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="通知内容" min-width="320" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="scope">
            <span :class="scope.row.readFlag === 0 ? 'tag-warn' : 'tag-ok'">
              {{ scope.row.readFlag === 0 ? '未读' : '已读' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="通知时间" width="180" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.readFlag === 0"
              link
              type="primary"
              :loading="markingId === scope.row.id"
              @click="readOne(scope.row)"
            >
              标记已读
            </el-button>
            <span v-else class="info-muted">--</span>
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
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import {
  getNotificationPage,
  getNotificationUnreadCount,
  markAllNotificationRead,
  markNotificationRead,
} from '../../api/notification';

const loading = ref(false);
const markingId = ref(null);
const markingAll = ref(false);
const rows = ref([]);
const total = ref(0);
const unreadCount = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  noticeType: '',
  readFlag: undefined,
  keyword: '',
});

function typeLabel(type) {
  if (type === 'alarm') {
    return '告警';
  }
  if (type === 'workorder') {
    return '工单';
  }
  return '系统';
}

function typeClass(type) {
  if (type === 'alarm') {
    return 'tag-danger';
  }
  if (type === 'workorder') {
    return 'tag-neutral';
  }
  return 'tag-ok';
}

async function loadUnreadCount() {
  try {
    const data = await getNotificationUnreadCount();
    unreadCount.value = Number(data.count || 0);
  } catch (_error) {
    unreadCount.value = 0;
  }
}

async function load() {
  loading.value = true;
  try {
    const params = {
      pageNum: query.pageNum,
      pageSize: query.pageSize,
    };
    if (query.noticeType) {
      params.noticeType = query.noticeType;
    }
    if (query.readFlag === 0 || query.readFlag === 1) {
      params.readFlag = query.readFlag;
    }
    if (query.keyword) {
      params.keyword = query.keyword;
    }
    const data = await getNotificationPage(params);
    rows.value = (data.records || []).map((item) => ({
      ...item,
      readFlag: Number(item.readFlag || 0),
    }));
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载通知失败');
  } finally {
    loading.value = false;
  }
}

async function search() {
  query.pageNum = 1;
  await Promise.all([load(), loadUnreadCount()]);
}

async function reset() {
  query.noticeType = '';
  query.readFlag = undefined;
  query.keyword = '';
  query.pageNum = 1;
  await Promise.all([load(), loadUnreadCount()]);
}

async function changePage(page) {
  query.pageNum = page;
  await load();
}

async function readOne(row) {
  markingId.value = row.id;
  try {
    await markNotificationRead(row.id);
    ElMessage.success('已标记已读');
    await Promise.all([load(), loadUnreadCount()]);
  } catch (error) {
    ElMessage.error(error.message || '操作失败');
  } finally {
    markingId.value = null;
  }
}

async function readAll() {
  markingAll.value = true;
  try {
    await markAllNotificationRead();
    ElMessage.success('全部已读完成');
    await Promise.all([load(), loadUnreadCount()]);
  } catch (error) {
    ElMessage.error(error.message || '操作失败');
  } finally {
    markingAll.value = false;
  }
}

onMounted(async () => {
  await Promise.all([load(), loadUnreadCount()]);
});
</script>
