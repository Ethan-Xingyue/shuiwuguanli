import request from '../utils/request';

export function getMonitorRealtime(params) {
  return request.get('/api/monitor/realtime', { params });
}

export function getMonitorHistory(params) {
  return request.get('/api/monitor/history', { params });
}

export function streamAiAdvice(params, { onMeta, onToken, onDone, onError }) {
  const token = localStorage.getItem('wm_token');
  const query = new URLSearchParams();
  if (params.deviceId) query.set('deviceId', params.deviceId);
  if (params.pointId) query.set('pointId', params.pointId);
  query.set('dataCount', params.dataCount ?? 20);

  const base = import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8080';
  const ctrl = new AbortController();

  fetch(`${base}/api/ai/advice/stream?${query}`, {
    headers: { Authorization: `Bearer ${token}` },
    signal: ctrl.signal,
  }).then(async (res) => {
    const reader = res.body.getReader();
    const decoder = new TextDecoder();
    let buf = '';
    let eventName = '';

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      buf += decoder.decode(value, { stream: true });
      const lines = buf.split('\n');
      buf = lines.pop(); // 保留未完整的行

      for (const line of lines) {
        if (line.startsWith('event:')) {
          eventName = line.slice(6).trim();
        } else if (line.startsWith('data:')) {
          const data = line.slice(5).trim();
          if (eventName === 'meta') onMeta?.(JSON.parse(data));
          else if (eventName === 'token') onToken?.(data);
          else if (eventName === 'done') onDone?.();
          eventName = '';
        }
      }
    }
    onDone?.();
  }).catch(onError);

  return ctrl;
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
