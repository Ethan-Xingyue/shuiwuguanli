<template>
  <div class="page-shell">
    <div class="page-title">
      <div>
        <h2>个人中心</h2>
        <p>查看账号信息并修改登录密码</p>
      </div>
    </div>

    <section class="profile-grid">
      <article class="panel" v-loading="loadingProfile">
        <h3>基本信息</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ profile.username }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ profile.name }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ profile.roleLabel }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ profile.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </article>

      <article class="panel">
        <h3>修改密码</h3>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="6em" class="password-form">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="form.oldPassword" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="form.newPassword" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="savePassword">保存修改</el-button>
          </el-form-item>
        </el-form>
      </article>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { changePassword, getUserProfile } from '../../api/system';
import { useUserStore } from '../../store/user';

const userStore = useUserStore();
const loadingProfile = ref(false);
const saving = ref(false);
const formRef = ref();

const profile = reactive({
  username: '',
  name: '',
  role: '',
  roleLabel: '',
  createTime: '',
});

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
});

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码至少6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的新密码不一致'));
          return;
        }
        callback();
      },
      trigger: 'blur',
    },
  ],
};

async function loadProfile() {
  loadingProfile.value = true;
  try {
    const data = await getUserProfile();
    profile.username = data.username;
    profile.name = data.name;
    profile.role = data.role;
    profile.roleLabel = data.roleLabel;
    profile.createTime = data.createTime;
    await userStore.refreshProfile();
  } catch (error) {
    ElMessage.error(error.message || '加载个人信息失败');
  } finally {
    loadingProfile.value = false;
  }
}

async function savePassword() {
  if (!formRef.value) {
    return;
  }
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  saving.value = true;
  try {
    await changePassword({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword,
    });
    ElMessage.success('密码修改成功，请重新登录');
    form.oldPassword = '';
    form.newPassword = '';
    form.confirmPassword = '';
  } catch (error) {
    ElMessage.error(error.message || '修改密码失败');
  } finally {
    saving.value = false;
  }
}

onMounted(() => {
  loadProfile();
});
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  gap: 12px;
}

.password-form {
  margin-top: 14px;
}

@media (max-width: 64rem) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
