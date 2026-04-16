<template>
  <div class="metric-ring">
    <div class="ring-shell">
      <svg class="ring-svg" viewBox="0 0 120 120" role="img" :aria-label="ariaLabel">
        <circle class="ring-track" cx="60" cy="60" :r="radius" />
        <circle
          class="ring-progress"
          cx="60"
          cy="60"
          :r="radius"
          :stroke-dasharray="dashArray"
          stroke-linecap="round"
        />
      </svg>
      <div class="ring-inner">
        <p>{{ label }}</p>
        <strong>{{ normalizedValue }}%</strong>
      </div>
    </div>
    <span>{{ subtitle }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  label: {
    type: String,
    required: true,
  },
  value: {
    type: Number,
    required: true,
  },
  subtitle: {
    type: String,
    default: '',
  },
});

const radius = 44;
const circumference = 2 * Math.PI * radius;

const normalizedValue = computed(() => Math.max(0, Math.min(100, Math.round(props.value))));
const dashArray = computed(() => {
  const progress = (normalizedValue.value / 100) * circumference;
  return `${progress} ${circumference}`;
});
const ariaLabel = computed(() => `${props.label} ${normalizedValue.value}%`);
</script>

<style scoped>
.metric-ring {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 0.5rem;
}

.ring-shell {
  position: relative;
  inline-size: min(100%, 8.5rem);
  aspect-ratio: 1;
  display: grid;
  place-items: center;
}

.ring-svg {
  inline-size: 100%;
  block-size: 100%;
  transform: rotate(-90deg);
}

.ring-track {
  fill: none;
  stroke: color-mix(in srgb, var(--brand-100) 75%, var(--surface));
  stroke-width: 9;
}

.ring-progress {
  fill: none;
  stroke: var(--brand-500);
  stroke-width: 9;
  transition: stroke-dasharray var(--motion-base) var(--ease-standard);
}

.ring-inner {
  position: absolute;
  inset: 1.55rem;
  border-radius: 50%;
  background: var(--surface);
  display: grid;
  place-items: center;
  text-align: center;
  border: 1px solid var(--line-soft);
}

.ring-inner p {
  margin: 0;
  font-size: 0.75rem;
  color: var(--text-secondary);
}

.ring-inner strong {
  font-size: 1.3rem;
  line-height: 1;
  font-weight: 600;
}

.metric-ring span {
  color: var(--text-secondary);
  font-size: 0.75rem;
}
</style>
