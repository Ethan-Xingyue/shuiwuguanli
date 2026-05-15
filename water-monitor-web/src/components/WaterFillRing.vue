<template>
  <div class="water-ring">
    <div class="ring-shell">
      <svg viewBox="0 0 120 120" class="ring-svg" :aria-label="`${label} ${normalizedValue}%`">
        <defs>
          <clipPath :id="clipId">
            <circle cx="60" cy="60" r="48" />
          </clipPath>
        </defs>

        <!-- Outer ring border -->
        <circle cx="60" cy="60" r="51" fill="none" stroke="rgba(15,41,69,0.10)" stroke-width="1" />
        <circle cx="60" cy="60" r="48" fill="rgba(255,255,255,0.55)" />

        <!-- Water fill clipped to inner circle -->
        <g :clip-path="`url(#${clipId})`">
          <!-- Static water body -->
          <rect x="0" :y="waterTop" width="120" height="120" fill="rgba(0, 119, 237, 0.18)" />

          <!-- Back wave (slower, darker) -->
          <g class="wave-strip wave-strip--back">
            <path
              v-for="i in 2"
              :key="`b${i}`"
              :transform="`translate(${(i - 1) * 240} 0)`"
              :d="`M0,${waterTop} Q60,${waterTop - 5} 120,${waterTop} T240,${waterTop} L240,120 L0,120 Z`"
              fill="rgba(0, 102, 204, 0.28)"
            />
          </g>

          <!-- Front wave (faster, lighter) -->
          <g class="wave-strip wave-strip--front">
            <path
              v-for="i in 2"
              :key="`f${i}`"
              :transform="`translate(${(i - 1) * 240} 0)`"
              :d="`M0,${waterTop + 3} Q60,${waterTop - 2} 120,${waterTop + 3} T240,${waterTop + 3} L240,120 L0,120 Z`"
              fill="rgba(41, 151, 255, 0.42)"
            />
          </g>
        </g>
      </svg>

      <div class="ring-text">
        <strong><CountUp :to="normalizedValue" />%</strong>
        <span>{{ label }}</span>
      </div>
    </div>
    <span class="ring-foot">{{ subtitle }}</span>
  </div>
</template>

<script setup>
import { computed, useId } from 'vue';
import CountUp from './CountUp.vue';

const props = defineProps({
  label: { type: String, required: true },
  value: { type: Number, required: true },
  subtitle: { type: String, default: '' },
});

const clipId = `water-clip-${useId()}`;

const normalizedValue = computed(() => Math.max(0, Math.min(100, Math.round(props.value))));

// SVG viewBox is 120 tall. Water top moves with value: 100% → top=0, 0% → top=120
const waterTop = computed(() => 120 - (normalizedValue.value / 100) * 120);
</script>

<style scoped>
.water-ring {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 8px;
}

.ring-shell {
  position: relative;
  inline-size: min(100%, 9rem);
  aspect-ratio: 1;
  display: grid;
  place-items: center;
}

.ring-svg {
  inline-size: 100%;
  block-size: 100%;
}

.ring-text {
  position: absolute;
  inset: 1.6rem;
  border-radius: 50%;
  display: grid;
  place-items: center;
  text-align: center;
  pointer-events: none;
  /* faint glass disc so the numbers float above the water */
  background: radial-gradient(circle, rgba(255,255,255,0.7) 0%, rgba(255,255,255,0.0) 70%);
}

.ring-text strong {
  font-size: 1.5rem;
  line-height: 1;
  font-weight: 600;
  color: var(--lin-ink);
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}

.ring-text span {
  font-size: 0.75rem;
  color: var(--lin-ink-subtle);
  margin-top: 4px;
}

.ring-foot {
  color: var(--lin-ink-subtle);
  font-size: 0.75rem;
  text-align: center;
}

/* 水面波浪左右涌动 */
.wave-strip {
  animation-name: wave-shift;
  animation-iteration-count: infinite;
  animation-timing-function: linear;
}

.wave-strip--back {
  animation-duration: 7s;
}

.wave-strip--front {
  animation-duration: 4.5s;
  animation-direction: reverse;
}

@keyframes wave-shift {
  from { transform: translateX(0); }
  to { transform: translateX(-240px); }
}

@media (prefers-reduced-motion: reduce) {
  .wave-strip { animation: none; }
}
</style>
