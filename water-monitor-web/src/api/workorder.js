import request from '../utils/request';

export function getWorkOrderPage(params) {
  return request.get('/api/workorder/page', { params });
}

export function getWorkOrderDetail(id) {
  return request.get(`/api/workorder/${id}`);
}

export function assignWorkOrder(id, data) {
  return request.post(`/api/workorder/assign/${id}`, data);
}

export function acceptWorkOrder(id) {
  return request.post(`/api/workorder/accept/${id}`);
}

export function finishWorkOrder(id, data) {
  return request.post(`/api/workorder/finish/${id}`, data);
}

export function closeWorkOrder(id) {
  return request.post(`/api/workorder/close/${id}`);
}
