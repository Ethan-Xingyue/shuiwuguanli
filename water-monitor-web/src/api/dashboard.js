import request from '../utils/request';

export function getDashboardSummary() {
  return request.get('/api/dashboard/summary');
}

export function getAlarmTrend() {
  return request.get('/api/dashboard/alarmTrend');
}

export function getWorkOrderStats() {
  return request.get('/api/dashboard/workOrderStats');
}

export function getDeviceStats() {
  return request.get('/api/dashboard/deviceStats');
}

export function getAlarmTypeStats() {
  return request.get('/api/dashboard/alarmTypeStats');
}

export function getAreaOnlineRate() {
  return request.get('/api/dashboard/areaOnlineRate');
}

export function getLatestAlarms() {
  return request.get('/api/dashboard/latestAlarms');
}
