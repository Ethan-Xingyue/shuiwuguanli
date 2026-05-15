import * as data from './data';

const roleMap = {
  admin: { role: 'admin', roleLabel: '管理员', name: '系统管理员' },
  monitor: { role: 'monitor', roleLabel: '监控员', name: '监控值班员' },
  operator: { role: 'operator', roleLabel: '运维人员', name: '现场运维员' },
};

// 工单状态机：派单 → 接单 → 完成；任何状态都可关闭
// 把原 mock 数据里的"王工/张工/李工"映射到 mock 用户账号（按 userRows 顺序）
// userRows: [0]=admin, [1]=monitor, [2]=operator
const aliasToUserIdx = { '王工': 0, '张工': 1, '李工': 2 };
const workOrderState = data.workOrderRows.map((row, i) => {
  const userIdx = aliasToUserIdx[row.assignee];
  const initialUser = userIdx !== undefined ? data.userRows[userIdx] : null;
  return {
    id: i + 1,
    ...row,
    assigneeId: initialUser ? userIdx + 1 : null,
    assigneeUsername: initialUser ? initialUser.username : null,
    content: `${row.title}：跟进现场处置进展，按 SOP 完成排查与复核。`,
    handleResult: row.status === '已完成' || row.status === '已关闭'
      ? '现场已处理，复核通过'
      : '',
  };
});

// 追加一条"待处理"工单，方便演示派单流程
workOrderState.unshift({
  id: workOrderState.length + 1,
  code: 'W20260414001',
  title: '东区流量计-02 离线复检',
  sourceAlarm: 'A20260414001',
  assignee: '-',
  assigneeId: null,
  assigneeUsername: null,
  status: '待处理',
  createTime: '2026-04-14 08:32:11',
  finishTime: '-',
  content: '东区流量计-02 上次心跳已 23 分钟无数据，需现场复检通信线路与电源。',
  handleResult: '',
});

let notificationAutoId = 1000;

function pushNotification(targetUsername, title, content) {
  const now = new Date().toISOString().slice(0, 19).replace('T', ' ');
  notificationSeed.unshift({
    id: ++notificationAutoId,
    targetUsername,
    title,
    content,
    createTime: now,
    readFlag: 0,
  });
  // 让 AppLayout 实时更新 Bell 角标
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new CustomEvent('mock-notification', {
      detail: { targetUsername, title },
    }));
  }
}

function currentUsername() {
  if (typeof window === 'undefined') return null;
  try {
    return JSON.parse(localStorage.getItem('wm_user') || '{}').username || null;
  } catch {
    return null;
  }
}

function visibleNotifications() {
  const me = currentUsername();
  if (!me) return notificationSeed;
  return notificationSeed.filter((n) => !n.targetUsername || n.targetUsername === me);
}

// 告警状态机：未处理 → 处理中 → 已确认 / 已关闭
const alarmState = data.alarmRows.map((row, i) => ({
  id: i + 1,
  ...row,
}));

function lookupId(url) {
  const m = url.match(/\/(\d+)(?:\?|$)/);
  return m ? Number(m[1]) : null;
}

// targetUsername = null 表示广播；其它表示定向给该用户
const notificationSeed = [
  {
    id: 1,
    targetUsername: null,
    title: '高优先级告警',
    content: '西门泵站-01 压力越上限，当前值 0.51 MPa',
    createTime: '2026-04-13 09:12:08',
    readFlag: 0,
  },
  {
    id: 2,
    targetUsername: 'admin',
    title: '工单已分派',
    content: '工单 W20260413001 已分派给王工',
    createTime: '2026-04-13 09:20:30',
    readFlag: 0,
  },
  {
    id: 3,
    targetUsername: null,
    title: '日报已生成',
    content: '4 月 12 日异常事件日报已可下载',
    createTime: '2026-04-13 08:00:00',
    readFlag: 1,
  },
];

const ok = (config, payload) => ({
  data: { code: 200, message: 'ok', data: payload },
  status: 200,
  statusText: 'OK',
  headers: {},
  config,
  request: {},
});

const pageWrap = (records, params = {}) => {
  const size = Number(params.pageSize) || records.length;
  const current = Number(params.pageNum) || 1;
  return {
    records,
    total: records.length,
    size,
    current,
  };
};

const withId = (rows) => rows.map((row, i) => ({ id: i + 1, ...row }));

function parseBody(body) {
  if (!body) return {};
  if (typeof body === 'string') {
    try {
      return JSON.parse(body);
    } catch {
      return {};
    }
  }
  return body;
}

function parseQuery(url) {
  const q = url.split('?')[1];
  if (!q) return {};
  return Object.fromEntries(new URLSearchParams(q));
}

const handlers = [
  // ============ 鉴权 ============
  ['POST', /^\/api\/auth\/login$/, (config) => {
    const body = parseBody(config.data);
    const username = body.username || 'admin';
    const meta = roleMap[username] || roleMap.admin;
    return {
      token: 'mock-token-' + Date.now(),
      profile: { username, ...meta },
    };
  }],
  ['POST', /^\/api\/auth\/logout$/, () => ({ success: true })],

  // ============ 用户中心 ============
  ['GET', /^\/api\/user\/profile$/, () => {
    const stored = JSON.parse(localStorage.getItem('wm_user') || '{}');
    const meta = roleMap[stored.username] || roleMap.admin;
    return { username: stored.username || 'admin', ...meta };
  }],
  ['GET', /^\/api\/user\/page$/, (config) => pageWrap(withId(data.userRows), parseQuery(config.url))],
  ['GET', /^\/api\/user\/roleOptions$/, () => [
    { value: 'admin', label: '管理员' },
    { value: 'monitor', label: '监控员' },
    { value: 'operator', label: '运维人员' },
  ]],
  ['GET', /^\/api\/user\/options$/, () => withId(data.userRows).map((u) => ({
    value: u.id,         // 数值 ID，匹配后端 assigneeId 协议
    label: u.name,
    username: u.username,
  }))],

  // ============ Dashboard ============
  ['GET', /^\/api\/dashboard\/summary$/, () => data.dashboardSummary],
  ['GET', /^\/api\/dashboard\/alarmTrend$/, () => data.alarmTrend],
  ['GET', /^\/api\/dashboard\/workOrderStats$/, () => data.workOrderStats],
  ['GET', /^\/api\/dashboard\/deviceStats$/, () => data.healthMetrics],
  ['GET', /^\/api\/dashboard\/alarmTypeStats$/, () => data.alarmTypeStats],
  ['GET', /^\/api\/dashboard\/areaOnlineRate$/, () => data.areaOnlineRate],
  ['GET', /^\/api\/dashboard\/latestAlarms$/, () => data.latestAlarms],

  // ============ 设备 ============
  ['GET', /^\/api\/device\/page$/, (config) => pageWrap(withId(data.deviceRows), parseQuery(config.url))],
  ['GET', /^\/api\/device\/options$/, () => withId(data.deviceRows).map((d) => ({
    id: d.id,
    value: d.code,
    label: d.name,
  }))],
  ['GET', /^\/api\/device\/\d+$/, () => ({
    ...withId(data.deviceRows)[0],
    points: data.pointRows.slice(0, 3),
    latestData: data.realtimeRows.slice(0, 3),
    recentAlarms: data.alarmRows.slice(0, 3),
  })],

  // ============ 测点 ============
  ['GET', /^\/api\/point\/page$/, (config) => pageWrap(withId(data.pointRows), parseQuery(config.url))],
  ['GET', /^\/api\/point\/options$/, () => withId(data.pointRows).map((p) => ({
    id: p.id,
    value: p.code,
    label: p.name,
  }))],
  ['GET', /^\/api\/point\/deviceOptions$/, () => withId(data.deviceRows).map((d) => ({
    id: d.id,
    value: d.code,
    label: d.name,
  }))],

  // ============ 告警 ============
  ['GET', /^\/api\/alarm\/page$/, (config) => pageWrap(alarmState, parseQuery(config.url))],
  ['GET', /^\/api\/alarm\/\d+$/, (config) => alarmState.find((r) => r.id === lookupId(config.url)) || alarmState[0]],
  ['POST', /^\/api\/alarm\/confirm\/\d+$/, (config) => {
    const row = alarmState.find((r) => r.id === lookupId(config.url));
    if (row) row.status = '已确认';
    return { success: true };
  }],
  ['POST', /^\/api\/alarm\/close\/\d+$/, (config) => {
    const row = alarmState.find((r) => r.id === lookupId(config.url));
    if (row) row.status = '已关闭';
    return { success: true };
  }],
  ['POST', /^\/api\/alarm\/toWorkOrder\/\d+$/, (config) => {
    const alarmId = lookupId(config.url);
    const alarm = alarmState.find((r) => r.id === alarmId);
    if (!alarm) return { success: false };
    const body = parseBody(config.data);
    const nextId = workOrderState.length + 1;
    const now = new Date().toISOString().slice(0, 19).replace('T', ' ');
    workOrderState.unshift({
      id: nextId,
      code: `W${now.replace(/[- :]/g, '').slice(0, 12)}${String(nextId).padStart(3, '0')}`,
      title: body.title || `${alarm.deviceName} 告警跟进`,
      sourceAlarm: alarm.code,
      assignee: '待派单',
      assigneeId: null,
      status: '待处理',
      createTime: now,
      finishTime: '-',
      content: body.content || `源自告警 ${alarm.code}（${alarm.alarmType}），请及时处理。`,
      handleResult: '',
    });
    alarm.status = '处理中';
    return { success: true, workOrderId: nextId };
  }],

  // ============ 工单 ============
  ['GET', /^\/api\/workorder\/page$/, (config) => {
    const q = parseQuery(config.url);
    let rows = workOrderState.slice();
    if (q.code) rows = rows.filter((r) => r.code.includes(q.code));
    if (q.title) rows = rows.filter((r) => r.title.includes(q.title));
    if (q.assignee) rows = rows.filter((r) => (r.assignee || '').includes(q.assignee));
    if (q.status) rows = rows.filter((r) => r.status === q.status);
    // "我的工单"过滤：mine=<username>
    if (q.mine) rows = rows.filter((r) => r.assigneeUsername === q.mine);
    return pageWrap(rows, q);
  }],
  ['GET', /^\/api\/workorder\/\d+$/, (config) => {
    return workOrderState.find((r) => r.id === lookupId(config.url)) || workOrderState[0];
  }],
  ['POST', /^\/api\/workorder\/assign\/\d+$/, (config) => {
    const row = workOrderState.find((r) => r.id === lookupId(config.url));
    if (!row) return { success: false };
    const body = parseBody(config.data);
    const userId = Number(body.assigneeId);
    const user = data.userRows[userId - 1];
    row.assigneeId = userId;
    row.assignee = user ? user.name : `用户${userId}`;
    row.assigneeUsername = user ? user.username : null;
    row.status = '已派单';
    // 派单通知 → 被指派人
    if (user) {
      pushNotification(
        user.username,
        `你有新工单 ${row.code}`,
        `${row.title}（来源告警 ${row.sourceAlarm || '-'}），请尽快接单处理。`,
      );
    }
    return { success: true };
  }],
  ['POST', /^\/api\/workorder\/accept\/\d+$/, (config) => {
    const row = workOrderState.find((r) => r.id === lookupId(config.url));
    if (row) row.status = '处理中';
    return { success: true };
  }],
  ['POST', /^\/api\/workorder\/finish\/\d+$/, (config) => {
    const row = workOrderState.find((r) => r.id === lookupId(config.url));
    if (!row) return { success: false };
    const body = parseBody(config.data);
    row.status = '已完成';
    row.handleResult = body.handleResult || '现场已处理';
    row.finishTime = new Date().toISOString().slice(0, 19).replace('T', ' ');
    return { success: true };
  }],
  ['POST', /^\/api\/workorder\/close\/\d+$/, (config) => {
    const row = workOrderState.find((r) => r.id === lookupId(config.url));
    if (row) row.status = '已关闭';
    return { success: true };
  }],

  // ============ 通知 ============
  ['GET', /^\/api\/notification\/page$/, (config) => pageWrap(visibleNotifications(), parseQuery(config.url))],
  ['GET', /^\/api\/notification\/unreadCount$/, () => ({
    count: visibleNotifications().filter((n) => Number(n.readFlag) === 0).length,
  })],
  ['POST', /^\/api\/notification\/read\/\d+$/, (config) => {
    const id = Number(config.url.split('/').pop());
    const hit = notificationSeed.find((n) => n.id === id);
    if (hit) hit.readFlag = 1;
    return { success: true };
  }],
  ['POST', /^\/api\/notification\/readAll$/, () => {
    const me = currentUsername();
    notificationSeed.forEach((n) => {
      if (!me || !n.targetUsername || n.targetUsername === me) {
        n.readFlag = 1;
      }
    });
    return { success: true };
  }],

  // ============ 监控 ============
  ['GET', /^\/api\/monitor\/realtime$/, () => ({
    kpis: data.realtimeKpis,
    rows: data.realtimeRows,
    records: data.realtimeRows,
    total: data.realtimeRows.length,
  })],
  ['GET', /^\/api\/monitor\/history$/, () => ({
    series: data.historySeries,
    records: data.historySeries.map(([time, value]) => ({ time, value })),
  })],

  // ============ 系统管理 ============
  ['GET', /^\/api\/system\/log\/page$/, (config) => pageWrap(withId(data.logRows), parseQuery(config.url))],
  ['GET', /^\/api\/rule\/page$/, (config) => pageWrap(withId(data.ruleRows), parseQuery(config.url))],
];

export default function mockAdapter(config) {
  return new Promise((resolve) => {
    setTimeout(() => {
      const method = (config.method || 'get').toUpperCase();
      const url = (config.url || '').split('?')[0];

      for (const [m, regex, handler] of handlers) {
        if (m === method && regex.test(url)) {
          resolve(ok(config, handler(config)));
          return;
        }
      }

      // 默认对所有写操作返回成功
      resolve(ok(config, { success: true }));
    }, 80);
  });
}
