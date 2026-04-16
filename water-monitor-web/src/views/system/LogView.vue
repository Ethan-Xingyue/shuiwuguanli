<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>操作日志</h2>
        <p>支持按操作人和操作类型查询</p>
      </div>
    </div>

    <section class="panel panel--glass">
      <el-form :model="query" inline class="filter-form">
        <el-form-item label="操作人">
          <el-input v-model="query.username" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-input v-model="query.type" clearable class="field-compact" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="panel panel--table">
      <el-table :data="rows" class="data-table" stripe v-loading="loading">
        <el-table-column prop="username" label="操作人" />
        <el-table-column prop="type" label="操作类型" />
        <el-table-column prop="content" label="操作内容" />
        <el-table-column prop="time" label="操作时间" />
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
import { getLogPage } from '../../api/system';

const loading = ref(false);
const rows = ref([]);
const total = ref(0);

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  type: '',
});

async function load() {
  loading.value = true;
  try {
    const data = await getLogPage(query);
    rows.value = data.records || [];
    total.value = Number(data.total || 0);
  } catch (error) {
    ElMessage.error(error.message || '加载日志失败');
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
  query.type = '';
  search();
}

function changePage(page) {
  query.pageNum = page;
  load();
}

onMounted(() => {
  load();
});
</script>
