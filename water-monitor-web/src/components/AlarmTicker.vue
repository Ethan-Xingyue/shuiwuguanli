<template>
  <div class="ticker">
    <div class="ticker__label">
      <span class="ticker__dot" />
      <span>实时告警</span>
    </div>
    <div class="ticker__track">
      <div class="ticker__rail">
        <span v-for="(item, i) in dupItems" :key="`a-${i}`" class="ticker__pill" :class="`pill--${item.level}`">
          <span class="pill__time">{{ item.time }}</span>
          <span class="pill__device">{{ item.device }}</span>
          <span class="pill__sep">·</span>
          <span class="pill__type">{{ item.type }}</span>
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  items: {
    type: Array,
    default: () => [],
  },
});

const fallback = [
  { time: '09:12', device: '西门泵站-01', type: '越上限', level: 'danger' },
  { time: '09:05', device: '南区流量计-03', type: '突变', level: 'warn' },
  { time: '08:56', device: '北水厂液位-12', type: '离线', level: 'danger' },
  { time: '08:44', device: '东区余氯-07', type: '低于下限', level: 'warn' },
];

const normalized = computed(() => {
  const source = Array.isArray(props.items) && props.items.length ? props.items : fallback;
  return source.map((it) => {
    const time = (it.alarmTime || it.time || '').slice(11, 16) || it.time || '--:--';
    const level = it.level === '高' ? 'danger' : it.level === '中' ? 'warn' : (it.level || 'warn');
    return {
      time,
      device: it.deviceName || it.device || '设备',
      type: it.alarmType || it.type || '告警',
      level: level === 'danger' ? 'danger' : 'warn',
    };
  });
});

// Duplicate items so the marquee loops seamlessly
const dupItems = computed(() => [...normalized.value, ...normalized.value]);
</script>

<style scoped>
.ticker {
  display: flex;
  align-items: stretch;
  gap: 0;
  height: 40px;
  border-radius: 9999px;
  border: 1px solid var(--glass-border);
  background: linear-gradient(125deg, rgba(255, 255, 255, 0.78), rgba(232, 240, 247, 0.62));
  backdrop-filter: saturate(180%) blur(14px);
  -webkit-backdrop-filter: saturate(180%) blur(14px);
  overflow: hidden;
}

.ticker__label {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 14px;
  background: linear-gradient(90deg, rgba(0, 102, 204, 0.18), rgba(0, 102, 204, 0.06));
  border-right: 1px solid var(--glass-border);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.2px;
  color: var(--lin-primary);
  flex-shrink: 0;
}

.ticker__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--lin-primary);
  box-shadow: 0 0 0 4px rgba(0, 102, 204, 0.18);
  animation: ticker-pulse 1.4s ease-in-out infinite;
}

@keyframes ticker-pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.85); }
}

.ticker__track {
  flex: 1;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  /* fade edges so pills appear/disappear softly */
  mask-image: linear-gradient(90deg, transparent 0, black 32px, black calc(100% - 32px), transparent 100%);
  -webkit-mask-image: linear-gradient(90deg, transparent 0, black 32px, black calc(100% - 32px), transparent 100%);
}

.ticker__rail {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 0 12px;
  white-space: nowrap;
  animation: ticker-scroll 32s linear infinite;
  will-change: transform;
}

.ticker:hover .ticker__rail {
  animation-play-state: paused;
}

@keyframes ticker-scroll {
  from { transform: translateX(0); }
  to { transform: translateX(-50%); }
}

.ticker__pill {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: 9999px;
  font-size: 12px;
  border: 1px solid transparent;
  font-family: "SF Mono", "JetBrains Mono", ui-monospace, monospace;
}

.ticker__pill.pill--danger {
  background: rgba(210, 54, 51, 0.10);
  border-color: rgba(210, 54, 51, 0.32);
  color: #a8201d;
}

.ticker__pill.pill--warn {
  background: rgba(184, 116, 31, 0.10);
  border-color: rgba(184, 116, 31, 0.32);
  color: #8a5510;
}

.pill__time {
  font-weight: 600;
  font-feature-settings: 'tnum';
}

.pill__device {
  color: var(--lin-ink);
  font-weight: 500;
}

.pill__sep {
  color: var(--lin-ink-tertiary);
}

.pill__type {
  color: var(--lin-ink-muted);
}

@media (prefers-reduced-motion: reduce) {
  .ticker__rail { animation: none; }
  .ticker__dot { animation: none; }
}
</style>
