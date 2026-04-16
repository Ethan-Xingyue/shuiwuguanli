import request from '../utils/request';

export function getDevicePage(params) {
  return request.get('/api/device/page', { params });
}

export function getDeviceDetail(id) {
  return request.get(`/api/device/${id}`);
}

export function addDevice(data) {
  return request.post('/api/device/add', data);
}

export function updateDevice(data) {
  return request.put('/api/device/update', data);
}

export function deleteDevice(id) {
  return request.delete(`/api/device/${id}`);
}

export function getDeviceOptions() {
  return request.get('/api/device/options');
}
