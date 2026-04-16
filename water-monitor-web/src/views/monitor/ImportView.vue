<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>数据导入</h2>
        <p>支持 CSV / Excel 上传并写入监测数据</p>
      </div>
    </div>

    <section class="panel panel--glass">
      <el-upload
        drag
        action="#"
        :auto-upload="false"
        :limit="1"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
        accept=".csv,.xls,.xlsx"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">拖拽文件到此处，或 <em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">支持 CSV / Excel，单次不超过 20 MB</div>
        </template>
      </el-upload>
      <div class="import-actions">
        <el-button @click="downloadTemplate">下载模板</el-button>
        <el-button type="primary" :loading="importing" @click="submitImport">确认导入</el-button>
      </div>
    </section>

    <section class="panel panel--table">
      <div class="panel-head">
        <h3>导入失败明细</h3>
        <span :class="importResult.failed > 0 ? 'tag-warn' : 'tag-ok'">失败 {{ importResult.failed }} 行</span>
      </div>
      <el-table :data="previewRows" class="data-table" :row-class-name="rowClass">
        <el-table-column prop="rowNum" label="行号" width="90" />
        <el-table-column prop="status" label="校验状态" width="110">
          <template #default="scope">
            <span :class="statusClass(scope.row.status)">{{ scope.row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="说明" />
      </el-table>
    </section>

    <section class="panel">
      <h3>导入结果</h3>
      <p class="info-muted">总计 {{ importResult.total }} 条，成功 {{ importResult.success }} 条，失败 {{ importResult.failed }} 条。</p>
      <el-button @click="clearState">重新上传</el-button>
    </section>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { UploadFilled } from '@element-plus/icons-vue';
import { importMonitorData } from '../../api/monitor';

const importing = ref(false);
const selectedFile = ref(null);
const importResult = reactive({
  total: 0,
  success: 0,
  failed: 0,
  failedRows: [],
});

const previewRows = computed(() => {
  if (!importResult.failedRows.length) {
    return [];
  }
  return importResult.failedRows.map((item) => ({
    rowNum: item.rowNum,
    status: '失败',
    reason: item.reason,
  }));
});

function handleFileChange(file) {
  selectedFile.value = file.raw;
}

function handleFileRemove() {
  selectedFile.value = null;
}

function rowClass() {
  return 'abnormal-row';
}

function statusClass(status) {
  return status === '通过' ? 'tag-ok' : 'tag-danger';
}

async function submitImport() {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择导入文件');
    return;
  }

  importing.value = true;
  try {
    const data = await importMonitorData(selectedFile.value);
    importResult.total = Number(data.total || 0);
    importResult.success = Number(data.success || 0);
    importResult.failed = Number(data.failed || 0);
    importResult.failedRows = Array.isArray(data.failedRows) ? data.failedRows : [];
    ElMessage.success('导入完成');
  } catch (error) {
    ElMessage.error(error.message || '导入失败');
  } finally {
    importing.value = false;
  }
}

function clearState() {
  selectedFile.value = null;
  importResult.total = 0;
  importResult.success = 0;
  importResult.failed = 0;
  importResult.failedRows = [];
}

function downloadTemplate() {
  const content = 'device_code,point_code,collect_time,metric_value\nD001,P001,2026-04-14 08:00:00,0.35\n';
  const blob = new Blob([content], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = 'monitor_template.csv';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
</script>

<style scoped>
.import-actions {
  margin-top: 14px;
  display: flex;
  gap: 10px;
}

:deep(.abnormal-row) {
  --el-table-tr-bg-color: #fff4f4;
}
</style>
