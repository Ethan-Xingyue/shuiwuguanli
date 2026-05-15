<template>
  <div class="login-page">
    <AuroraBackground />
    <BubbleField :count="16" />

    <header class="login-nav">
      <div class="brand">
        <span class="brand-mark">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none">
            <path d="M12 2 4.5 9.5a7.5 7.5 0 1 0 15 0L12 2Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" />
            <path d="M8 14a4 4 0 0 0 8 0" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </span>
        <span class="brand-name">AquaFlow</span>
      </div>
      <span class="caption">城市水务异常监测平台 · v2.0</span>
    </header>

    <main class="login-grid">
      <section class="hero">
        <span class="eyebrow">Realtime · Anomaly · Workflow</span>
        <h1 class="display-xl">
          一屏掌握<br />
          <span class="gradient-text">城市水网的脉搏</span>
        </h1>
        <p class="hero-sub">
          实时态势、异常告警与工单闭环 —— 设备、测点、运维三层联动，
          为水务运行中心提供从感知到处置的全链路洞察。
        </p>
        <ul class="hero-marks">
          <li><span class="dot dot--ok" /> 设备在线率与区域分布</li>
          <li><span class="dot dot--info" /> 告警趋势与突变识别</li>
          <li><span class="dot dot--warn" /> 工单分派与闭环跟踪</li>
        </ul>
      </section>

      <section class="form-side">
        <div class="form-card">
          <div class="form-card__header">
            <span class="eyebrow">Sign In</span>
            <h2>登录系统</h2>
            <p>输入账号密码访问实时数据，或点击下方角色一键体验</p>
          </div>

          <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                size="large"
                placeholder="用户名"
                clearable
                autocomplete="username"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                size="large"
                show-password
                placeholder="密码"
                clearable
                autocomplete="current-password"
              />
            </el-form-item>

            <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
              登录
              <span class="arrow">→</span>
            </el-button>
          </el-form>

          <div class="role-divider"><span>体验账号</span></div>

          <div class="role-grid">
            <button
              v-for="r in roles"
              :key="r.username"
              type="button"
              class="role-chip"
              :class="{ active: form.username === r.username }"
              @click="fillRole(r)"
            >
              <span class="role-chip__row">
                <strong>{{ r.label }}</strong>
                <span class="role-chip__user">{{ r.username }}</span>
              </span>
              <span class="role-chip__hint">{{ r.hint }}</span>
            </button>
          </div>

          <div class="form-card__foot">
            <span class="caption">默认密码 admin123</span>
            <span class="status-dot"><span class="dot dot--ok" /> Mock 模式 · 数据为示例</span>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '../../store/user';
import AuroraBackground from '../../components/AuroraBackground.vue';
import BubbleField from '../../components/BubbleField.vue';

const router = useRouter();
const userStore = useUserStore();
const formRef = ref();
const loading = ref(false);

const form = reactive({
  username: 'admin',
  password: 'admin123',
});

const roles = [
  { username: 'admin', password: 'admin123', label: '管理员', hint: '完整功能 · 含系统管理' },
  { username: 'monitor', password: 'admin123', label: '监控员', hint: '实时 · 告警 · 历史' },
  { username: 'operator', password: 'admin123', label: '运维员', hint: '工单与现场处置' },
];

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
};

function fillRole(r) {
  form.username = r.username;
  form.password = r.password;
}

async function handleLogin() {
  if (!formRef.value) return;
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;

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
  position: relative;
  min-height: 100vh;
  background: var(--lin-canvas);
  color: var(--lin-ink);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.login-nav {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 32px;
  border-bottom: 1px solid var(--lin-hairline);
  background: var(--glass-fill-strong);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  color: var(--lin-primary-hover);
  background: color-mix(in srgb, var(--lin-primary) 14%, transparent);
  border: 1px solid color-mix(in srgb, var(--lin-primary) 36%, transparent);
  border-radius: 8px;
}

.brand-name {
  font-weight: 600;
  font-size: 15px;
  letter-spacing: -0.2px;
}

.login-grid {
  position: relative;
  z-index: 2;
  flex: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  align-items: center;
  gap: 64px;
  padding: clamp(32px, 6vw, 96px);
  max-width: 1280px;
  width: 100%;
  margin: 0 auto;
}

.hero {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 580px;
}

.hero h1 {
  margin: 0;
}

.hero-sub {
  margin: 0;
  font-size: 18px;
  line-height: 1.55;
  color: var(--lin-ink-muted);
  max-width: 540px;
}

.hero-marks {
  margin: 8px 0 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hero-marks li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--lin-ink-muted);
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 9999px;
  display: inline-block;
  flex-shrink: 0;
}

.dot--ok { background: var(--lin-success); box-shadow: 0 0 0 4px color-mix(in srgb, var(--lin-success) 22%, transparent); }
.dot--info { background: var(--lin-primary); box-shadow: 0 0 0 4px color-mix(in srgb, var(--lin-primary) 22%, transparent); }
.dot--warn { background: var(--lin-warn); box-shadow: 0 0 0 4px color-mix(in srgb, var(--lin-warn) 22%, transparent); }

.form-side {
  display: grid;
  place-items: center;
}

.form-card {
  width: min(100%, 420px);
  background: var(--glass-fill-strong);
  border: 1px solid var(--glass-border);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  border-radius: 18px;
  padding: 32px;
  position: relative;
  box-shadow: var(--shadow-product);
}

.form-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1px;
  background: linear-gradient(135deg, color-mix(in srgb, var(--lin-primary) 32%, transparent), transparent 55%);
  -webkit-mask:
    linear-gradient(#000 0 0) content-box,
    linear-gradient(#000 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
}

.form-card__header {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 24px;
}

.form-card__header h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
  line-height: 1.15;
  letter-spacing: -0.5px;
  color: var(--lin-ink);
}

.form-card__header p {
  margin: 0;
  font-size: 13px;
  line-height: 1.5;
  color: var(--lin-ink-subtle);
}

.login-btn {
  width: 100%;
  margin-top: 4px;
  height: 44px;
  /* Apple signature pill capsule */
  border-radius: 9999px !important;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: -0.008em;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.arrow {
  display: inline-block;
  transition: transform var(--motion-fast) var(--ease-standard);
}

.login-btn:hover .arrow {
  transform: translateX(3px);
}

.role-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 24px 0 16px;
  color: var(--lin-ink-subtle);
  font-size: 12px;
  letter-spacing: 0.3px;
  text-transform: uppercase;
}

.role-divider::before,
.role-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--lin-hairline);
}

.role-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.role-chip {
  appearance: none;
  background: var(--lin-surface-1);
  border: 1px solid var(--lin-hairline);
  border-radius: 12px;
  padding: 10px 12px;
  cursor: pointer;
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 4px;
  transition:
    background-color var(--motion-fast) var(--ease-standard),
    border-color var(--motion-fast) var(--ease-standard),
    transform 120ms var(--ease-apple);
}

.role-chip:hover {
  background: var(--lin-surface-2);
  border-color: var(--lin-hairline-strong);
}

.role-chip:active {
  transform: scale(0.96);
}

.role-chip.active {
  border-color: color-mix(in srgb, var(--lin-primary) 50%, transparent);
  background: color-mix(in srgb, var(--lin-primary) 8%, white);
}

.role-chip__row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 6px;
}

.role-chip__row strong {
  font-size: 13px;
  font-weight: 600;
  color: var(--lin-ink);
}

.role-chip__user {
  font-family: "JetBrains Mono", "SF Mono", ui-monospace, monospace;
  font-size: 11px;
  color: var(--lin-ink-subtle);
}

.role-chip__hint {
  font-size: 11px;
  color: var(--lin-ink-subtle);
  line-height: 1.4;
}

.form-card__foot {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--lin-hairline);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.status-dot {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: var(--lin-ink-subtle);
}

:deep(.el-form-item) {
  margin-bottom: 12px;
}

@media (max-width: 60rem) {
  .login-grid {
    grid-template-columns: 1fr;
    gap: 32px;
    padding: 32px 24px;
  }

  .hero {
    text-align: left;
  }

  .role-grid {
    grid-template-columns: 1fr;
  }
}
</style>
