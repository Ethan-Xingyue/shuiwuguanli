<template>
  <div class="login-page">
    <section class="visual-side" aria-label="品牌视觉区">
      <img
        class="hero-image"
        src="https://images.unsplash.com/photo-1573164574511-73c773193279?auto=format&fit=crop&w=1680&q=80"
        alt="自然光环境中讨论业务数据的多元化团队"
        loading="lazy"
      />
      <div class="visual-mask"></div>
      <div class="visual-content">
        <div class="visual-badge">AquaFlow Analytics</div>
        <h1>城市水务异常监测平台</h1>
        <p>接入实时后端接口，支持监测、告警与工单闭环联调。</p>
        <ul>
          <li>实时态势、异常趋势与处理进度同屏观察</li>
          <li>按角色动态呈现菜单与操作入口</li>
          <li>设备、测点、告警、工单全流程页面联动</li>
        </ul>
      </div>
    </section>

    <section class="form-side">
      <div class="form-card">
        <h2>登录系统</h2>
        <p>请输入账号密码访问实时数据</p>

        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" size="large" placeholder="用户名" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              size="large"
              show-password
              placeholder="密码"
              clearable
            />
          </el-form-item>

          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form>

        <div class="demo-box">
          <h3>默认账号</h3>
          <p><strong>admin / admin123</strong>（管理员）</p>
          <p><strong>monitor / admin123</strong>（监控员）</p>
          <p><strong>operator / admin123</strong>（运维人员）</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '../../store/user';

const router = useRouter();
const userStore = useUserStore();
const formRef = ref();
const loading = ref(false);

const form = reactive({
  username: 'admin',
  password: 'admin123',
});

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
};

async function handleLogin() {
  if (!formRef.value) {
    return;
  }

  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) {
    return;
  }

  loading.value = true;
  try {
    await userStore.login(form);
    ElMessage.success('登录成功，欢迎回来');
    router.push('/dashboard');
  } catch (error) {
    ElMessage.error(error.message || '登录失败');
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 0.92fr);
  background: var(--bg-canvas);
}

.visual-side {
  position: relative;
  overflow: hidden;
  min-height: 20rem;
}

.hero-image {
  position: absolute;
  inset: 0;
  inline-size: 100%;
  block-size: 100%;
  object-fit: cover;
}

.visual-mask {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(115deg, rgba(6, 28, 52, 0.84), rgba(16, 54, 89, 0.72) 55%, rgba(29, 94, 149, 0.52)),
    linear-gradient(180deg, rgba(10, 25, 42, 0) 40%, rgba(10, 25, 42, 0.56));
}

.visual-content {
  position: relative;
  z-index: 1;
  color: #f3f7fc;
  padding: clamp(1.75rem, 2.2vw, 3.5rem);
  max-inline-size: 34rem;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.visual-badge {
  width: fit-content;
  border: 1px solid rgba(243, 247, 252, 0.35);
  border-radius: var(--radius-sm);
  padding: 0.3125rem 0.625rem;
  font-size: 0.75rem;
  letter-spacing: 0.08em;
}

.visual-side h1 {
  margin: 0;
  font-size: clamp(1.9rem, 2.5vw, 2.8rem);
  line-height: 1.2;
  letter-spacing: 0.01em;
}

.visual-side p {
  margin: 0;
  font-size: 0.95rem;
  line-height: 1.65;
  color: rgba(243, 247, 252, 0.9);
}

.visual-side ul {
  margin: 0.4rem 0 0;
  padding-left: 1.1rem;
  line-height: 1.8;
  font-size: 0.875rem;
  color: rgba(243, 247, 252, 0.92);
}

.form-side {
  display: grid;
  place-items: center;
  padding: clamp(1rem, 2vw, 2rem);
}

.form-card {
  width: min(100%, 27rem);
  border-radius: var(--radius-md);
  border: 1px solid var(--line-soft);
  background: color-mix(in srgb, var(--surface) 93%, var(--bg-pane));
  box-shadow: var(--shadow-panel);
  padding: clamp(1.25rem, 1.6vw, 1.9rem);
}

.form-card h2 {
  margin: 0;
  font-size: 1.75rem;
  line-height: 1.2;
  font-weight: 600;
}

.form-card p {
  margin: 0.5rem 0 1.25rem;
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.login-btn {
  width: 100%;
  margin-top: 0.25rem;
}

.demo-box {
  margin-top: 1rem;
  padding: 0.75rem;
  border-radius: var(--radius-sm);
  border: 1px solid var(--line-soft);
  background: var(--surface-muted);
}

.demo-box h3 {
  margin: 0 0 0.4rem;
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.demo-box p {
  margin: 0.25rem 0;
  font-size: 0.8125rem;
}

@media (max-width: 61rem) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .visual-content {
    max-inline-size: 100%;
  }
}
</style>
