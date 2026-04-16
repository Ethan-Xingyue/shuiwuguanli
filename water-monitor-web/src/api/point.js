import request from '../utils/request';

export function getPointPage(params) {
  return request.get('/api/point/page', { params });
}

export function addPoint(data) {
  return request.post('/api/point/add', data);
}

export function updatePoint(data) {
  return request.put('/api/point/update', data);
}

export function deletePoint(id) {
  return request.delete(`/api/point/${id}`);
}

export function getPointOptions(params) {
  return request.get('/api/point/options', { params });
}

export function getPointDeviceOptions() {
  return request.get('/api/point/deviceOptions');
}
