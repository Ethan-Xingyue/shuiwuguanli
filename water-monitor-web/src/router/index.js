import { createRouter, createWebHashHistory } from 'vue-router';
import AppLayout from '../layout/AppLayout.vue';

const routes = [
  {
    path: '/login',
    name: 'login',
    meta: { title: '登录' },
    component: () => import('../views/login/LoginView.vue'),
  },
  {
    path: '/',
    component: AppLayout,
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        meta: { title: '首页驾驶舱' },
        component: () => import('../views/dashboard/DashboardView.vue'),
      },
      {
        path: 'device/list',
        name: 'device-list',
        meta: { title: '设备管理', roles: ['admin'] },
        component: () => import('../views/device/DeviceListView.vue'),
      },
      {
        path: 'point/list',
        name: 'point-list',
        meta: { title: '测点管理', roles: ['admin'] },
        component: () => import('../views/point/PointListView.vue'),
      },
      {
        path: 'monitor/realtime',
        name: 'monitor-realtime',
        meta: { title: '实时监控', roles: ['admin', 'monitor'] },
        component: () => import('../views/monitor/RealtimeView.vue'),
      },
      {
        path: 'monitor/history',
        name: 'monitor-history',
        meta: { title: '历史数据' },
        component: () => import('../views/monitor/HistoryView.vue'),
      },
      {
        path: 'monitor/import',
        name: 'monitor-import',
        meta: { title: '数据导入', roles: ['admin'] },
        component: () => import('../views/monitor/ImportView.vue'),
      },
      {
        path: 'alarm/list',
        name: 'alarm-list',
        meta: { title: '告警管理', roles: ['admin', 'monitor'] },
        component: () => import('../views/alarm/AlarmListView.vue'),
      },
      {
        path: 'workorder/list',
        name: 'workorder-list',
        meta: { title: '工单管理' },
        component: () => import('../views/workorder/WorkOrderListView.vue'),
      },
      {
        path: 'notification/history',
        name: 'notification-history',
        meta: { title: '历史通知' },
        component: () => import('../views/notification/NotificationHistoryView.vue'),
      },
      {
        path: 'system/user',
        name: 'system-user',
        meta: { title: '用户管理', roles: ['admin'] },
        component: () => import('../views/system/UserManageView.vue'),
      },
      {
        path: 'system/rule',
        name: 'system-rule',
        meta: { title: '告警规则管理', roles: ['admin'] },
        component: () => import('../views/system/RuleManageView.vue'),
      },
      {
        path: 'system/log',
        name: 'system-log',
        meta: { title: '操作日志', roles: ['admin'] },
        component: () => import('../views/system/LogView.vue'),
      },
      {
        path: 'profile',
        name: 'profile',
        meta: { title: '个人中心' },
        component: () => import('../views/profile/ProfileView.vue'),
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

router.beforeEach((to) => {
  const token = localStorage.getItem('wm_token');
  const role = localStorage.getItem('wm_role') || '';

  if (to.path === '/login' && token) {
    return '/dashboard';
  }

  if (to.path !== '/login' && !token) {
    return '/login';
  }

  const denied = to.matched.find((record) => {
    const allowedRoles = record.meta.roles;
    return Array.isArray(allowedRoles) && !allowedRoles.includes(role);
  });

  if (denied) {
    return '/dashboard';
  }

  return true;
});

export default router;
