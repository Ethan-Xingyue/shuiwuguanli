import * as data from './data';

const roleMap = {
  admin: { role: 'admin', roleLabel: '管理员', name: '系统管理员' },
  monitor: { role: 'monitor', roleLabel: '监控员', name: '监控值班员' },
  operator: { role: 'operator', roleLabel: '运维人员', name: '现场运维员' },
};

const notificationSeed = [
  {
    id: 1,
    title: '高优先级告警',
    content: '西门泵站-01 压力越上限，当前值 0.51 MPa',
    createTime: '2026-04-13 09:12:08',
    readFlag: 0,
  },
  {
    id: 2,
    title: '工单已分派',
    content: '工单 W20260413001 已分派给王工',
    createTime: '2026-04-13 09:20:30',
    readFlag: 0,
  },
  {
    id: 3,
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
    id: u.id,
    value: u.username,
    label: u.name,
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
  ['GET', /^\/api\/alarm\/page$/, (config) => pageWrap(withId(data.alarmRows), parseQuery(config.url))],
  ['GET', /^\/api\/alarm\/\d+$/, () => withId(data.alarmRows)[0]],

  // ============ 工单 ============
  ['GET', /^\/api\/workorder\/page$/, (config) => pageWrap(withId(data.workOrderRows), parseQuery(config.url))],
  ['GET', /^\/api\/workorder\/\d+$/, () => withId(data.workOrderRows)[0]],

  // ============ 通知 ============
  ['GET', /^\/api\/notification\/page$/, (config) => pageWrap(notificationSeed, parseQuery(config.url))],
  ['GET', /^\/api\/notification\/unreadCount$/, () => ({
    count: notificationSeed.filter((n) => Number(n.readFlag) === 0).length,
  })],
  ['POST', /^\/api\/notification\/read\/\d+$/, (config) => {
    const id = Number(config.url.split('/').pop());
    const hit = notificationSeed.find((n) => n.id === id);
    if (hit) hit.readFlag = 1;
    return { success: true };
  }],
  ['POST', /^\/api\/notification\/readAll$/, () => {
    notificationSeed.forEach((n) => { n.readFlag = 1; });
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
