import request from '../utils/request';

export function getAlarmPage(params) {
  return request.get('/api/alarm/page', { params });
}

export function getAlarmDetail(id) {
  return request.get(`/api/alarm/${id}`);
}

export function confirmAlarm(id) {
  return request.post(`/api/alarm/confirm/${id}`);
}

export function closeAlarm(id) {
  return request.post(`/api/alarm/close/${id}`);
}

export function alarmToWorkOrder(id, data) {
  return request.post(`/api/alarm/toWorkOrder/${id}`, data);
}
