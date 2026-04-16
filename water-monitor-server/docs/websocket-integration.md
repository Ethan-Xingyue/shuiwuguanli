# WebSocket Integration Guide (Notification MVP)

This project now includes notification push with WebSocket:

- Endpoint: `/ws/notifications`
- Auth: JWT token in query string (`?token=<jwt>`)
- Payload example:

```json
{"type":"UNREAD_COUNT","unreadCount":3}
```

## 1) Local development

1. Start backend (`http://127.0.0.1:8080`).
2. Start frontend (`http://127.0.0.1:5173`).
3. Login from frontend to get `wm_token`.
4. Frontend auto-connects to:
   - `ws://127.0.0.1:8080/ws/notifications?token=<jwt>`

## 2) Frontend environment configuration

- API base:
  - `VITE_API_BASE_URL=http://your-backend-host:8080`
- Optional WebSocket base (recommended for reverse proxy):
  - `VITE_WS_BASE_URL=wss://your-domain.com`

If `VITE_WS_BASE_URL` is missing, frontend derives WebSocket base from `VITE_API_BASE_URL`.

## 3) Backend CORS/Origin setup

`application.yml` now controls allowed origins:

```yaml
app:
  cors:
    allowed-origins:
      - http://localhost:5173
      - http://127.0.0.1:5173
```

For production, replace with your frontend domain, for example:

```yaml
app:
  cors:
    allowed-origins:
      - https://water.example.com
```

## 4) Nginx reverse proxy example

```nginx
server {
    listen 443 ssl;
    server_name water.example.com;

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    location /ws/ {
        proxy_pass http://127.0.0.1:8080/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_read_timeout 600s;
    }
}
```

## 5) Quick verification

1. Browser DevTools -> Network -> WS, confirm handshake status is `101`.
2. Trigger a business event:
   - close work order: `POST /api/workorder/close/{id}`
3. Verify browser receives:
   - `{"type":"UNREAD_COUNT","unreadCount":...}`
