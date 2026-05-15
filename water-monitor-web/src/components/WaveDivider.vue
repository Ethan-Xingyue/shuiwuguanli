<template>
  <div class="wave-divider" :class="{ 'wave-divider--flipped': flipped }" :style="rootStyle">
    <svg viewBox="0 0 1440 80" preserveAspectRatio="none" class="wave-svg">
      <g class="wave wave-1">
        <path :d="path" />
        <path :d="path" transform="translate(1440 0)" />
      </g>
      <g class="wave wave-2">
        <path :d="path" />
        <path :d="path" transform="translate(1440 0)" />
      </g>
      <g class="wave wave-3">
        <path :d="path" />
        <path :d="path" transform="translate(1440 0)" />
      </g>
    </svg>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  height: { type: Number, default: 64 },
  flipped: { type: Boolean, default: false },
});

const rootStyle = computed(() => ({ height: `${props.height}px` }));

const path = 'M0,40 C240,12 480,68 720,40 C960,12 1200,68 1440,40 L1440,80 L0,80 Z';
</script>

<style scoped>
.wave-divider {
  position: relative;
  width: 100%;
  overflow: hidden;
  pointer-events: none;
}

.wave-divider--flipped {
  transform: scaleY(-1);
}

.wave-svg {
  width: 100%;
  height: 100%;
  display: block;
}

.wave {
  animation-name: wave-march;
  animation-iteration-count: infinite;
  animation-timing-function: linear;
  will-change: transform;
}

/* 后层最浅最慢 */
.wave-1 {
  fill: rgba(0, 102, 204, 0.10);
  animation-duration: 18s;
}

/* 中层中等深，反向，制造交错错觉 */
.wave-2 {
  fill: rgba(41, 151, 255, 0.18);
  animation-duration: 12s;
  animation-direction: reverse;
  transform: translateY(8px);
}

/* 前层最深最快 */
.wave-3 {
  fill: rgba(0, 119, 237, 0.26);
  animation-duration: 9s;
  transform: translateY(16px);
}

@keyframes wave-march {
  from { transform: translateX(0); }
  to { transform: translateX(-1440px); }
}

.wave-2 { animation-name: wave-march-2; }
.wave-3 { animation-name: wave-march-3; }

@keyframes wave-march-2 {
  from { transform: translateX(0) translateY(8px); }
  to { transform: translateX(-1440px) translateY(8px); }
}

@keyframes wave-march-3 {
  from { transform: translateX(0) translateY(16px); }
  to { transform: translateX(-1440px) translateY(16px); }
}

@media (prefers-reduced-motion: reduce) {
  .wave { animation: none; }
}
</style>
