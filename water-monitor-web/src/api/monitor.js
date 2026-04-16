import request from '../utils/request';

export function getMonitorRealtime(params) {
  return request.get('/api/monitor/realtime', { params });
}

export function getMonitorHistory(params) {
  return request.get('/api/monitor/history', { params });
}

export function importMonitorData(file) {
  const formData = new FormData();
  formData.append('file', file);
  return request.post('/api/monitor/import', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
}
