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

onMounted(async () => {
  try {
    await userStore.refreshProfile();
  } catch (_error) {
    // Ignore refresh failures and keep current session snapshot.
  }
  await Promise.all([loadUnreadCount(), loadNotifications()]);
  connectNoticeSocket();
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
});
</script>

<style scoped>
.layout-root {
  height: 100vh;
  min-height: 100vh;
  overflow: hidden;
}

.layout-aside {
  position: sticky;
  top: 0;
  height: 100vh;
  overflow: hidden;
  border-right: 1px solid color-mix(in srgb, var(--brand-700) 28%, transparent);
  background: linear-gradient(180deg, #11375d 0%, #154b7f 56%, #1d5d95 100%);
  color: #f5f9ff;
  transition: width var(--motion-base) var(--ease-standard);
}

.layout-body {
  min-width: 0;
  min-height: 0;
}

.brand-zone {
  display: flex;
  align-items: center;
  gap: 0.625rem;
  padding: 1rem 0.875rem 0.875rem;
}

.brand-logo {
  inline-size: 2rem;
  block-size: 2rem;
  border-radius: var(--radius-sm);
  display: grid;
  place-items: center;
  font-weight: 700;
  color: #0f355d;
  background: linear-gradient(145deg, #f5fbff, #cfe4f9);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand-text strong {
  font-size: 0.875rem;
  letter-spacing: 0.02em;
}

.brand-text span {
  font-size: 0.6875rem;
  opacity: 0.82;
  letter-spacing: 0.02em;
}

.menu-scroll {
  height: calc(100vh - 4rem);
}

.main-menu {
  border: none;
  background: transparent;
}

.main-menu :deep(.el-menu-item),
.main-menu :deep(.el-sub-menu__title) {
  color: rgba(244, 249, 255, 0.92);
  border-radius: var(--radius-sm);
  margin: 0.1875rem 0.5rem;
  height: 2.5rem;
  font-size: 1rem;
  font-weight: 500;
}

.main-menu:not(.el-menu--collapse) :deep(.el-menu-item),
.main-menu:not(.el-menu--collapse) :deep(.el-sub-menu__title) {
  justify-content: center;
  padding-left: 0 !important;
  padding-right: 0 !important;
}

.main-menu:not(.el-menu--collapse) :deep(.el-sub-menu__title .el-sub-menu__icon-arrow) {
  position: static;
  margin-left: 0.375rem;
  margin-top: 0;
}

.main-menu :deep(.el-menu-item:hover),
.main-menu :deep(.el-sub-menu__title:hover) {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.12);
}

.main-menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.16);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.2);
}

.main-menu :deep(.el-sub-menu .el-menu) {
  background: rgba(10, 43, 74, 0.2);
}

.menu-icon {
  width: 1.125rem;
}

.layout-header {
  position: sticky;
  top: 0;
  z-index: 20;
  border-bottom: 1px solid var(--glass-stroke);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.78), rgba(248, 251, 255, 0.72));
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.56);
  backdrop-filter: blur(0.625rem);
  height: 4.25rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.625rem;
}

.ghost-btn {
  border-color: var(--line-soft);
  color: var(--text-secondary);
  background: var(--surface-muted);
}

.head-title h1 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
}

.head-title span {
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 0.625rem;
}

.header-tag {
  font-size: 0.75rem;
  padding: 0.35rem 0.625rem;
  border-radius: var(--radius-sm);
  color: var(--brand-700);
  border: 1px solid color-mix(in srgb, var(--brand-500) 30%, transparent);
  background: color-mix(in srgb, var(--brand-100) 65%, var(--surface));
}

.badge-item :deep(.el-badge__content) {
  border: none;
  background: var(--danger);
}

.notify-panel {
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
}

.notify-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.notify-head strong {
  font-size: 0.875rem;
}

.notify-empty {
  color: var(--text-secondary);
  font-size: 0.8125rem;
  padding: 0.75rem 0;
}

.notify-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  max-height: 20rem;
  overflow-y: auto;
}

.notify-item {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-sm);
  padding: 0.5rem 0.625rem;
  background: var(--surface);
}

.notify-item.unread {
  border-color: color-mix(in srgb, var(--brand-500) 42%, var(--line-soft));
  background: color-mix(in srgb, var(--brand-100) 32%, var(--surface));
}

.notify-item-title {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
}

.notify-item-title strong {
  font-size: 0.8125rem;
  color: var(--text-primary);
}

.notify-item-title span {
  color: var(--text-subtle);
  font-size: 0.75rem;
}

.notify-item p {
  margin: 0.375rem 0;
  color: var(--text-secondary);
  font-size: 0.75rem;
  line-height: 1.45;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 0.625rem;
  padding: 0.25rem 0.625rem 0.25rem 0.25rem;
  border-radius: var(--radius-sm);
  border: 1px solid var(--line-soft);
  background: var(--surface-muted);
  cursor: pointer;
  transition: border-color var(--motion-fast) var(--ease-standard);
}

.user-chip:hover {
  border-color: var(--line-strong);
}

.avatar {
  background: linear-gradient(140deg, var(--brand-600), var(--brand-400));
  color: #ffffff;
}

.user-meta {
  display: flex;
  flex-direction: column;
}

.user-meta strong {
  font-size: 0.8125rem;
  line-height: 1.25;
}

.user-meta span {
  color: var(--text-secondary);
  font-size: 0.6875rem;
}

.layout-main {
  background: var(--bg-pane);
  padding: 1.125rem;
  min-height: 0;
  overflow-y: auto;
}

@media (max-width: 50rem) {
  .layout-header {
    padding: 0 0.625rem;
    gap: 0.5rem;
  }

  .header-tag,
  .user-meta {
    display: none;
  }

  .layout-main {
    padding: 0.75rem;
  }
}
</style>
