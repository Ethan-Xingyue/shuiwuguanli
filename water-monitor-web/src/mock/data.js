export const dashboardSummary = [
  { title: '设备总数', value: 126, trend: '+8', status: 'ok' },
  { title: '在线设备数', value: 98, trend: '77.8%', status: 'ok' },
  { title: '离线设备数', value: 21, trend: '较昨日 -3', status: 'warn' },
  { title: '今日告警数', value: 37, trend: '高优先级 6', status: 'danger' },
  { title: '待处理工单', value: 12, trend: '处理中 7', status: 'warn' },
];

export const healthMetrics = [
  { label: '设备在线率', value: 75, subtitle: '较上周 +2.4%' },
  { label: '测点健康度', value: 92, subtitle: '稳定区间' },
  { label: '数据完整率', value: 86, subtitle: '缺包率 1.8%' },
];

export const alarmTrend = [
  { date: '04-07', total: 18 },
  { date: '04-08', total: 21 },
  { date: '04-09', total: 23 },
  { date: '04-10', total: 17 },
  { date: '04-11', total: 28 },
  { date: '04-12', total: 25 },
  { date: '04-13', total: 31 },
];

export const alarmTypeStats = [
  { name: '越上限', value: 16 },
  { name: '低于下限', value: 7 },
  { name: '突变', value: 8 },
  { name: '冻结', value: 4 },
  { name: '离线', value: 6 },
];

export const workOrderStats = [
  { name: '待处理', value: 9 },
  { name: '处理中', value: 7 },
  { name: '已完成', value: 24 },
  { name: '已关闭', value: 4 },
];

export const areaOnlineRate = [
  { area: '东城区', rate: 91 },
  { area: '西城区', rate: 83 },
  { area: '南城区', rate: 76 },
  { area: '北城区', rate: 88 },
  { area: '开发区', rate: 69 },
];

export const latestAlarms = [
  {
    deviceName: '西门泵站-01',
    alarmType: '越上限',
    level: '高',
    time: '2026-04-13 09:12:08',
    status: '未处理',
  },
  {
    deviceName: '南区流量计-03',
    alarmType: '突变',
    level: '中',
    time: '2026-04-13 09:05:21',
    status: '处理中',
  },
  {
    deviceName: '北水厂液位-12',
    alarmType: '离线',
    level: '高',
    time: '2026-04-13 08:56:42',
    status: '已确认',
  },
  {
    deviceName: '东区余氯-07',
    alarmType: '低于下限',
    level: '中',
    time: '2026-04-13 08:44:33',
    status: '已关闭',
  },
];

export const deviceRows = [
  {
    code: 'D001',
    name: '西门泵站-01',
    type: '压力',
    area: '西城区',
    address: '西门供水管网 A 段',
    status: 'online',
    createTime: '2026-03-01 10:20:00',
  },
  {
    code: 'D002',
    name: '东区流量计-02',
    type: '流量',
    area: '东城区',
    address: '东环路 18 号',
    status: 'offline',
    createTime: '2026-03-03 09:12:10',
  },
  {
    code: 'D003',
    name: '南水厂余氯-03',
    type: '水质',
    area: '南城区',
    address: '南水厂二级沉淀池',
    status: 'fault',
    createTime: '2026-03-06 08:05:00',
  },
  {
    code: 'D004',
    name: '北区液位监测-04',
    type: '液位',
    area: '北城区',
    address: '北区高位水池',
    status: 'online',
    createTime: '2026-03-10 14:28:20',
  },
  {
    code: 'D005',
    name: '开发区流量计-11',
    type: '流量',
    area: '开发区',
    address: '科创大道主干线',
    status: 'online',
    createTime: '2026-03-14 12:40:51',
  },
];

export const pointRows = [
  {
    code: 'P001',
    name: '西门主压',
    device: '西门泵站-01',
    metricType: '压力',
    unit: 'MPa',
    upper: 0.48,
    lower: 0.21,
    enabled: true,
  },
  {
    code: 'P002',
    name: '东环流量',
    device: '东区流量计-02',
    metricType: '流量',
    unit: 'm3/h',
    upper: 140,
    lower: 25,
    enabled: true,
  },
  {
    code: 'P003',
    name: '南厂余氯',
    device: '南水厂余氯-03',
    metricType: '水质',
    unit: 'mg/L',
    upper: 1.2,
    lower: 0.3,
    enabled: true,
  },
  {
    code: 'P004',
    name: '北区液位',
    device: '北区液位监测-04',
    metricType: '液位',
    unit: 'm',
    upper: 8,
    lower: 2,
    enabled: false,
  },
];

export const realtimeKpis = [
  {
    label: '平均压力',
    value: '0.36 MPa',
    max: '0.51 MPa',
    min: '0.22 MPa',
    abnormal: 3,
  },
  {
    label: '平均流量',
    value: '76.4 m3/h',
    max: '122.0 m3/h',
    min: '18.3 m3/h',
    abnormal: 4,
  },
  {
    label: '平均余氯',
    value: '0.67 mg/L',
    max: '1.04 mg/L',
    min: '0.31 mg/L',
    abnormal: 1,
  },
  {
    label: '平均液位',
    value: '4.8 m',
    max: '7.1 m',
    min: '2.5 m',
    abnormal: 2,
  },
];

export const realtimeRows = [
  {
    deviceName: '西门泵站-01',
    pointName: '西门主压',
    metricType: '压力',
    value: 0.51,
    unit: 'MPa',
    upper: 0.48,
    lower: 0.21,
    collectTime: '2026-04-13 09:15:08',
    status: 'abnormal',
  },
  {
    deviceName: '东区流量计-02',
    pointName: '东环流量',
    metricType: '流量',
    value: 84.2,
    unit: 'm3/h',
    upper: 140,
    lower: 25,
    collectTime: '2026-04-13 09:15:04',
    status: 'normal',
  },
  {
    deviceName: '南水厂余氯-03',
    pointName: '南厂余氯',
    metricType: '水质',
    value: 0.29,
    unit: 'mg/L',
    upper: 1.2,
    lower: 0.3,
    collectTime: '2026-04-13 09:14:57',
    status: 'abnormal',
  },
  {
    deviceName: '北区液位监测-04',
    pointName: '北区液位',
    metricType: '液位',
    value: 4.5,
    unit: 'm',
    upper: 8,
    lower: 2,
    collectTime: '2026-04-13 09:14:50',
    status: 'normal',
  },
];

export const historySeries = [
  ['08:00', 0.34],
  ['08:05', 0.35],
  ['08:10', 0.38],
  ['08:15', 0.43],
  ['08:20', 0.49],
  ['08:25', 0.47],
  ['08:30', 0.44],
  ['08:35', 0.4],
  ['08:40', 0.36],
  ['08:45', 0.35],
  ['08:50', 0.34],
];

export const alarmRows = [
  {
    code: 'A20260413001',
    deviceName: '西门泵站-01',
    pointName: '西门主压',
    alarmType: '越上限',
    level: '高',
    content: '压力超上限，当前值 0.51 MPa',
    alarmTime: '2026-04-13 09:12:08',
    status: '未处理',
  },
  {
    code: 'A20260413002',
    deviceName: '南水厂余氯-03',
    pointName: '南厂余氯',
    alarmType: '低于下限',
    level: '中',
    content: '余氯低于下限，当前值 0.29 mg/L',
    alarmTime: '2026-04-13 08:44:33',
    status: '处理中',
  },
  {
    code: 'A20260412009',
    deviceName: '北区液位监测-04',
    pointName: '北区液位',
    alarmType: '离线',
    level: '高',
    content: '设备离线超过 10 分钟',
    alarmTime: '2026-04-12 21:11:02',
    status: '已确认',
  },
  {
    code: 'A20260412001',
    deviceName: '开发区流量计-11',
    pointName: '开发区流量',
    alarmType: '突变',
    level: '中',
    content: '流量突变，变化量 37 m3/h',
    alarmTime: '2026-04-12 10:30:16',
    status: '已关闭',
  },
];

export const workOrderRows = [
  {
    code: 'W20260413001',
    title: '西门泵站压力异常处理',
    sourceAlarm: 'A20260413001',
    assignee: '王工',
    status: '处理中',
    createTime: '2026-04-13 09:20:30',
    finishTime: '-',
  },
  {
    code: 'W20260412007',
    title: '北区液位离线检查',
    sourceAlarm: 'A20260412009',
    assignee: '张工',
    status: '已完成',
    createTime: '2026-04-12 21:20:10',
    finishTime: '2026-04-12 23:05:44',
  },
  {
    code: 'W20260411003',
    title: '开发区流量突变核查',
    sourceAlarm: 'A20260412001',
    assignee: '李工',
    status: '已关闭',
    createTime: '2026-04-11 14:30:06',
    finishTime: '2026-04-11 17:12:28',
  },
];

export const userRows = [
  {
    username: 'admin',
    name: '系统管理员',
    role: '管理员',
    status: true,
    createTime: '2026-03-01 08:00:00',
  },
  {
    username: 'monitor',
    name: '监控值班员',
    role: '监控员',
    status: true,
    createTime: '2026-03-05 09:30:00',
  },
  {
    username: 'operator',
    name: '现场运维员',
    role: '运维人员',
    status: true,
    createTime: '2026-03-06 15:18:00',
  },
];

export const ruleRows = [
  {
    name: '压力越限规则',
    type: '阈值',
    metric: '压力',
    threshold: '上限 0.48, 下限 0.21',
    enabled: true,
  },
  {
    name: '流量突变规则',
    type: '突变',
    metric: '流量',
    threshold: '变化量 > 25',
    enabled: true,
  },
  {
    name: '离线规则',
    type: '离线',
    metric: '全部',
    threshold: '10 分钟无新数据',
    enabled: true,
  },
];

export const logRows = [
  {
    username: 'admin',
    type: '新增设备',
    content: '新增设备 D005 开发区流量计-11',
    time: '2026-04-13 08:12:26',
  },
  {
    username: 'monitor',
    type: '确认告警',
    content: '确认告警 A20260412009',
    time: '2026-04-12 21:13:48',
  },
  {
    username: 'operator',
    type: '完成工单',
    content: '完成工单 W20260412007',
    time: '2026-04-12 23:05:44',
  },
];
