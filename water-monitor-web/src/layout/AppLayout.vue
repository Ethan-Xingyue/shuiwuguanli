<template>
  <el-container class="layout-root">
    <el-aside :width="collapsed ? '3.5rem' : '11rem'" class="layout-aside">
      <div class="brand-zone">
        <div class="brand-logo">A</div>
        <div v-if="!collapsed" class="brand-text">
          <strong>AquaFlow</strong>
          <span>Analytics</span>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="route.path"
          :collapse="collapsed"
          :collapse-transition="false"
          router
          class="main-menu"
        >
          <template v-for="item in visibleMenu" :key="item.path">
            <el-sub-menu v-if="item.children" :index="item.path">
              <template #title>
                <component :is="item.icon" class="menu-icon" />
                <span>{{ item.label }}</span>
              </template>
              <el-menu-item
                v-for="child in item.children"
                :key="child.path"
                :index="child.path"
              >
                <component :is="child.icon" class="menu-icon" />
                <span>{{ child.label }}</span>
              </el-menu-item>
            </el-sub-menu>

            <el-menu-item v-else :index="item.path">
              <component :is="item.icon" class="menu-icon" />
              <span>{{ item.label }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container class="layout-body">
      <el-header class="layout-header">
        <div class="header-left">
          <el-button class="ghost-btn" circle @click="collapsed = !collapsed">
            <el-icon><Fold /></el-icon>
          </el-button>
          <div class="head-title">
            <h1>{{ route.meta.title || '城市水务异常监测平台' }}</h1>
            <span>{{ nowText }}</span>
          </div>
        </div>

        <div class="header-right">
          <span class="header-tag">实时后端数据</span>
          <el-popover placement="bottom-end" :width="360" trigger="click" @show="loadNotifications">
            <template #reference>
              <el-badge :value="unreadCount" :max="99" :hidden="unreadCount === 0" class="badge-item">
                <el-button class="ghost-btn" circle>
                  <el-icon><Bell /></el-icon>
                </el-button>
              </el-badge>
            </template>

            <div class="notify-panel">
              <div class="notify-head">
                <strong>通知</strong>
                <el-button link type="primary" :disabled="unreadCount === 0" @click="readAllNotifications">
                  全部已读
                </el-button>
              </div>

              <el-skeleton :loading="noticeLoading" :rows="3" animated>
                <template #default>
                  <div v-if="notices.length === 0" class="notify-empty">暂无通知</div>
                  <ul v-else class="notify-list">
                    <li v-for="item in notices" :key="item.id" :class="['notify-item', { unread: Number(item.readFlag) === 0 }]">
                      <div class="notify-item-title">
                        <strong>{{ item.title }}</strong>
                        <span>{{ formatNoticeTime(item.createTime) }}</span>
                      </div>
                      <p>{{ item.content }}</p>
                      <el-button
                        v-if="Number(item.readFlag) === 0"
                        link
                        type="primary"
                        @click="readOneNotification(item)"
                      >
                        标记已读
                      </el-button>
                    </li>
                  </ul>
                </template>
              </el-skeleton>
            </div>
          </el-popover>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-chip">
              <el-avatar :size="34" class="avatar">{{ initial }}</el-avatar>
              <div class="user-meta">
                <strong>{{ userStore.profile.name || '未登录用户' }}</strong>
                <span>{{ userStore.profile.roleLabel || '访客' }}</span>
              </div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  Bell,
  CircleCheck,
  Cpu,
  DataAnalysis,
  Document,
  Files,
  Fold,
  Monitor,
  Notebook,
  Position,
  Setting,
  User,
  Warning,
} from '@element-plus/icons-vue';
import { ElMessage, ElNotification } from 'element-plus';
import { useUserStore } from '../store/user';
import {
  getNotificationPage,
  getNotificationUnreadCount,
  markAllNotificationRead,
  markNotificationRead,
} from '../api/notification';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const collapsed = ref(false);
const unreadCount = ref(0);
const notices = ref([]);
const noticeLoading = ref(false);
let noticeSocket = null;
let reconnectTimer = null;
let socketManualClose = false;

const menuTree = [
  {
    path: '/dashboard',
    label: '首页驾驶舱',
    icon: DataAnalysis,
  },
  {
    path: '/device/list',
    label: '设备管理',
    icon: Cpu,
    roles: ['admin'],
  },
  {
    path: '/point/list',
    label: '测点管理',
    icon: Position,
    roles: ['admin'],
  },
  {
    path: '/monitor/realtime',
    label: '实时监控',
    icon: Monitor,
    roles: ['admin', 'monitor'],
  },
  {
    path: '/monitor/history',
    label: '历史数据',
    icon: Files,
  },
  {
    path: '/alarm/list',
    label: '告警管理',
    icon: Warning,
    roles: ['admin', 'monitor'],
  },
  {
    path: '/workorder/list',
    label: '工单管理',
    icon: Notebook,
  },
  {
    path: '/notification/history',
    label: '历史通知',
    icon: Bell,
  },
  {
    path: '/system',
    label: '系统管理',
    icon: Setting,
    roles: ['admin'],
    children: [
      {
        path: '/system/user',
        label: '用户管理',
        icon: User,
      },
      {
        path: '/system/rule',
        label: '告警规则管理',
        icon: CircleCheck,
      },
      {
        path: '/system/log',
        label: '操作日志',
        icon: Document,
      },
      {
        path: '/monitor/import',
        label: '数据导入',
        icon: Files,
      },
    ],
  },
  {
    path: '/profile',
    label: '个人中心',
    icon: User,
  },
];

const visibleMenu = computed(() => {
  const role = userStore.profile.role;

  return menuTree
    .filter((item) => !item.roles || item.roles.includes(role))
    .map((item) => {
      if (!item.children) {
        return item;
      }

      const children = item.children.filter(
        (child) => !child.roles || child.roles.includes(role),
      );
      return {
        ...item,
        children,
      };
    })
    .filter((item) => !item.children || item.children.length);
});

const initial = computed(() => {
  const name = userStore.profile.name;
  return name ? name.slice(0, 1) : 'U';
});

const nowText = ref('');

function updateNowText() {
  const now = new Date();
  nowText.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(
    now.getDate(),
  ).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(
    now.getMinutes(),
  ).padStart(2, '0')}`;
}

updateNowText();
const timer = setInterval(updateNowText, 60000);

function buildWsUrl() {
  const useMock = (import.meta.env.VITE_USE_MOCK ?? 'true') !== 'false';
  if (useMock) {
    return '';
  }
  const token = localStorage.getItem('wm_token');
  if (!token) {
    return '';
  }
  const wsEnvBase = import.meta.env.VITE_WS_BASE_URL;
  let baseUrl = wsEnvBase || import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8080';
  if (!/^wss?:\/\//i.test(baseUrl) && /^https?:\/\//i.test(baseUrl)) {
    baseUrl = baseUrl.replace(/^http/i, 'ws');
  }
  if (!/^wss?:\/\//i.test(baseUrl) && baseUrl.startsWith('/')) {
    baseUrl = `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.host}`;
  }
  const wsBase = baseUrl
    .replace(/^http/i, 'ws')
    .replace(/\/api\/?$/i, '')
    .replace(/\/$/, '');
  return `${wsBase}/ws/notifications?token=${encodeURIComponent(token)}`;
}

async function loadUnreadCount() {
  try {
    const data = await getNotificationUnreadCount();
    unreadCount.value = Number(data.count || 0);
  } catch (_error) {
    unreadCount.value = 0;
  }
}

async function loadNotifications() {
  noticeLoading.value = true;
  try {
    const data = await getNotificationPage({ pageNum: 1, pageSize: 8 });
    notices.value = Array.isArray(data.records) ? data.records : [];
  } catch (_error) {
    notices.value = [];
  } finally {
    noticeLoading.value = false;
  }
}

async function readOneNotification(item) {
  try {
    await markNotificationRead(item.id);
    await Promise.all([loadUnreadCount(), loadNotifications()]);
  } catch (error) {
    ElMessage.error(error.message || '标记已读失败');
  }
}

async function readAllNotifications() {
  try {
    await markAllNotificationRead();
    await Promise.all([loadUnreadCount(), loadNotifications()]);
  } catch (error) {
    ElMessage.error(error.message || '全部已读失败');
  }
}

function formatNoticeTime(text) {
  if (!text) {
    return '--';
  }
  return String(text).slice(5, 16);
}

function connectNoticeSocket() {
  const url = buildWsUrl();
  if (!url) {
    return;
  }
  socketManualClose = false;
  if (noticeSocket) {
    noticeSocket.close();
    noticeSocket = null;
  }
  const socket = new WebSocket(url);
  noticeSocket = socket;

  socket.onmessage = (event) => {
    try {
      const payload = JSON.parse(event.data || '{}');
      if (payload.type === 'UNREAD_COUNT') {
        unreadCount.value = Number(payload.unreadCount || 0);
        return;
      }
      if (payload.type === 'NEW_NOTICE' && payload.notice) {
        notices.value = [payload.notice, ...notices.value.filter((item) => item.id !== payload.notice.id)].slice(0, 8);
        ElNotification({
          title: payload.notice.title || '新通知',
          message: payload.notice.content || '',
          type: 'info',
          duration: 2800,
        });
      }
    } catch (_error) {
      // Ignore malformed payload.
    }
  };

  socket.onclose = () => {
    noticeSocket = null;
    if (socketManualClose) {
      return;
    }
    if (reconnectTimer) {
      clearTimeout(reconnectTimer);
    }
    reconnectTimer = setTimeout(() => {
      connectNoticeSocket();
    }, 5000);
  };
}

function disconnectNoticeSocket() {
  socketManualClose = true;
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
  if (noticeSocket) {
    noticeSocket.close();
    noticeSocket = null;
  }
}

async function handleMockNotification(event) {
  const me = userStore.profile.username;
  const target = event?.detail?.targetUsername;
  // 只在通知是发给当前用户时弹层 + 刷角标（防止派单方误以为收到自己派的单）
  if (target && me && target !== me) return;
  await Promise.all([loadUnreadCount(), loadNotifications()]);
  if (event?.detail?.title) {
    ElNotification({
      title: event.detail.title,
      message: '点击右上角铃铛查看详情',
      type: 'info',
      duration: 3200,
      position: 'top-right',
    });
  }
}

onMounted(async () => {
  try {
    await userStore.refreshProfile();
  } catch (_error) {
    // Ignore refresh failures and keep current session snapshot.
  }
  await Promise.all([loadUnreadCount(), loadNotifications()]);
  connectNoticeSocket();
  window.addEventListener('mock-notification', handleMockNotification);
});

function handleCommand(command) {
  if (command === 'logout') {
    disconnectNoticeSocket();
    userStore.logout();
    router.push('/login');
    return;
  }

  if (command === 'profile') {
    router.push('/profile');
  }
}

onBeforeUnmount(() => {
  clearInterval(timer);
  disconnectNoticeSocket();
  window.removeEventListener('mock-notification', handleMockNotification);
});
</script>

<style scoped>
.layout-root {
  height: 100vh;
  min-height: 100vh;
  overflow: hidden;
  background: transparent;
}

.layout-aside {
  position: sticky;
  top: 0;
  height: 100vh;
  overflow: hidden;
  border-right: 1px solid var(--glass-border);
  /* 侧栏也吃潮水：白玻璃 + 背后模糊，让左侧水带透出来 */
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.88) 0%, rgba(245, 248, 252, 0.78) 100%);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  color: var(--lin-ink);
  transition: width var(--motion-base) var(--ease-standard);
  box-shadow: 1px 0 2px rgba(15, 41, 69, 0.04);
}

.layout-body {
  min-width: 0;
  min-height: 0;
  background: transparent;
}

.brand-zone {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 16px 16px;
  border-bottom: 1px solid var(--lin-hairline);
}

.brand-logo {
  inline-size: 32px;
  block-size: 32px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  font-weight: 600;
  color: var(--lin-primary-hover);
  background: color-mix(in srgb, var(--lin-primary) 14%, transparent);
  border: 1px solid color-mix(in srgb, var(--lin-primary) 36%, transparent);
  font-family: "Inter", system-ui, sans-serif;
  letter-spacing: -0.04em;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text strong {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: -0.2px;
  color: var(--lin-ink);
}

.brand-text span {
  font-size: 11px;
  color: var(--lin-ink-subtle);
  letter-spacing: 0.4px;
  text-transform: uppercase;
  margin-top: 1px;
}

.menu-scroll {
  height: calc(100vh - 4.5rem);
  padding: 8px 0;
}

.main-menu {
  border: none !important;
  background: transparent !important;
}

.main-menu :deep(.el-menu-item),
.main-menu :deep(.el-sub-menu__title) {
  color: var(--lin-ink-subtle);
  background: transparent;
  border-radius: 8px;
  margin: 2px 10px;
  height: 36px;
  line-height: 36px;
  font-size: 13.5px;
  font-weight: 500;
  letter-spacing: -0.1px;
  padding-left: 12px !important;
  transition:
    color var(--motion-fast) var(--ease-standard),
    background-color var(--motion-fast) var(--ease-standard);
}

.main-menu :deep(.el-menu-item:hover),
.main-menu :deep(.el-sub-menu__title:hover) {
  color: var(--lin-ink);
  background: var(--lin-surface-2);
}

.main-menu :deep(.el-menu-item.is-active) {
  color: var(--lin-ink);
  background: var(--lin-surface-3);
  box-shadow: inset 2px 0 0 var(--lin-primary);
}

.main-menu :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: var(--lin-ink);
}

.main-menu :deep(.el-sub-menu .el-menu) {
  background: transparent;
  padding-left: 8px;
}

.main-menu :deep(.el-sub-menu .el-menu-item) {
  height: 32px;
  line-height: 32px;
  font-size: 13px;
  font-weight: 400;
  color: var(--lin-ink-subtle);
}

.main-menu :deep(.el-menu-item.is-active::after) {
  content: '';
  display: none;
}

.menu-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  color: currentColor;
}

.layout-header {
  position: sticky;
  top: 0;
  z-index: 20;
  border-bottom: 1px solid var(--lin-hairline);
  background: var(--glass-fill-strong);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.ghost-btn {
  background: transparent !important;
  border: 1px solid var(--lin-hairline) !important;
  color: var(--lin-ink-muted) !important;
  width: 32px !important;
  height: 32px !important;
  border-radius: 8px !important;
}

.ghost-btn:hover {
  background: var(--lin-surface-2) !important;
  border-color: var(--lin-hairline-strong) !important;
  color: var(--lin-ink) !important;
}

.head-title {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.head-title h1 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: -0.2px;
  color: var(--lin-ink);
}

.head-title span {
  font-size: 11px;
  color: var(--lin-ink-subtle);
  margin-top: 2px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-tag {
  font-size: 11px;
  font-weight: 500;
  padding: 4px 10px;
  border-radius: 9999px;
  color: var(--lin-primary-hover);
  background: color-mix(in srgb, var(--lin-primary) 14%, transparent);
  border: 1px solid color-mix(in srgb, var(--lin-primary) 36%, transparent);
  letter-spacing: 0.3px;
  text-transform: uppercase;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.header-tag::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 9999px;
  background: var(--lin-primary-hover);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--lin-primary) 24%, transparent);
  animation: pulse 1.6s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.45; }
}

.badge-item :deep(.el-badge__content) {
  border: none;
  background: var(--lin-danger);
}

.notify-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notify-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.notify-head strong {
  font-size: 14px;
  color: var(--lin-ink);
  font-weight: 600;
}

.notify-empty {
  color: var(--lin-ink-subtle);
  font-size: 13px;
  padding: 12px 0;
  text-align: center;
}

.notify-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 320px;
  overflow-y: auto;
}

.notify-item {
  border: 1px solid var(--lin-hairline);
  border-radius: 10px;
  padding: 10px 12px;
  background: var(--lin-surface-1);
}

.notify-item.unread {
  border-color: color-mix(in srgb, var(--lin-primary) 50%, var(--lin-hairline));
  background: color-mix(in srgb, var(--lin-primary) 10%, var(--lin-surface-1));
}

.notify-item-title {
  display: flex;
  justify-content: space-between;
  gap: 8px;
}

.notify-item-title strong {
  font-size: 13px;
  font-weight: 600;
  color: var(--lin-ink);
  letter-spacing: -0.1px;
}

.notify-item-title span {
  color: var(--lin-ink-subtle);
  font-size: 11px;
  font-family: "JetBrains Mono", "SF Mono", ui-monospace, monospace;
}

.notify-item p {
  margin: 6px 0;
  color: var(--lin-ink-muted);
  font-size: 12px;
  line-height: 1.5;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 10px 4px 4px;
  border-radius: 9999px;
  border: 1px solid var(--lin-hairline);
  background: var(--lin-surface-2);
  cursor: pointer;
  transition:
    border-color var(--motion-fast) var(--ease-standard),
    background-color var(--motion-fast) var(--ease-standard);
}

.user-chip:hover {
  border-color: var(--lin-hairline-strong);
  background: var(--lin-surface-3);
}

.avatar {
  background: linear-gradient(135deg, var(--lin-primary), var(--lin-primary-hover)) !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  font-size: 13px !important;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.user-meta strong {
  font-size: 13px;
  font-weight: 600;
  color: var(--lin-ink);
  letter-spacing: -0.1px;
}

.user-meta span {
  color: var(--lin-ink-subtle);
  font-size: 11px;
}

.layout-main {
  background: transparent;
  padding: 24px;
  min-height: 0;
  overflow-y: auto;
}

@media (max-width: 50rem) {
  .layout-header {
    padding: 0 16px;
    gap: 8px;
  }

  .header-tag,
  .user-meta {
    display: none;
  }

  .layout-main {
    padding: 16px;
  }
}
</style>
