import request from '../utils/request';

export function getNotificationPage(params) {
  return request.get('/api/notification/page', { params });
}

export function getNotificationUnreadCount() {
  return request.get('/api/notification/unreadCount');
}

export function markNotificationRead(id) {
  return request.post(`/api/notification/read/${id}`);
}

export function markAllNotificationRead() {
  return request.post('/api/notification/readAll');
}
