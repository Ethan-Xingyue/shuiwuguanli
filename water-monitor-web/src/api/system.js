import request from '../utils/request';

export function getUserPage(params) {
  return request.get('/api/user/page', { params });
}

export function addUser(data) {
  return request.post('/api/user/add', data);
}

export function updateUser(data) {
  return request.put('/api/user/update', data);
}

export function deleteUser(id) {
  return request.delete(`/api/user/${id}`);
}

export function resetUserPassword(data) {
  return request.post('/api/user/resetPassword', data);
}

export function changePassword(data) {
  return request.post('/api/user/changePassword', data);
}

export function getUserProfile() {
  return request.get('/api/user/profile');
}

export function getRoleOptions() {
  return request.get('/api/user/roleOptions');
}

export function getUserOptions() {
  return request.get('/api/user/options');
}

export function getRulePage(params) {
  return request.get('/api/rule/page', { params });
}

export function addRule(data) {
  return request.post('/api/rule/add', data);
}

export function updateRule(data) {
  return request.put('/api/rule/update', data);
}

export function deleteRule(id) {
  return request.delete(`/api/rule/${id}`);
}

export function getLogPage(params) {
  return request.get('/api/system/log/page', { params });
}
