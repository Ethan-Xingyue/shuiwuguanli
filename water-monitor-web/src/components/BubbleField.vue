<template>
  <div class="bubble-field" aria-hidden="true">
    <span
      v-for="i in count"
      :key="i"
      class="bubble"
      :style="bubbleStyle(i)"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  count: { type: Number, default: 14 },
});

function bubbleStyle(i) {
  // Deterministic pseudo-random based on index so SSR/HMR stays stable
  const seed = (n) => (Math.sin(i * 12.9898 + n) * 43758.5453) % 1;
  const left = Math.abs(seed(1)) * 100;          // 0–100%
  const size = 6 + Math.abs(seed(2)) * 18;       // 6–24px
  const duration = 12 + Math.abs(seed(3)) * 14;  // 12–26s
  const delay = -Math.abs(seed(4)) * 18;         // negative so they're staggered already
  const opacity = 0.18 + Math.abs(seed(5)) * 0.32;
  const drift = (seed(6) * 60).toFixed(1);       // -30 to +30 px sway

  return {
    left: `${left}%`,
    width: `${size}px`,
    height: `${size}px`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`,
    opacity,
    '--drift': `${drift}px`,
  };
}
</script>

<style scoped>
.bubble-field {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 1;
}

.bubble {
  position: absolute;
  bottom: -40px;
  border-radius: 50%;
  background:
    radial-gradient(circle at 32% 28%, rgba(255, 255, 255, 0.85) 0%, rgba(255, 255, 255, 0.3) 30%, transparent 70%),
    radial-gradient(circle, rgba(41, 151, 255, 0.32) 0%, transparent 70%);
  border: 1px solid rgba(255, 255, 255, 0.4);
  animation-name: bubble-rise;
  animation-iteration-count: infinite;
  animation-timing-function: cubic-bezier(0.22, 0.61, 0.36, 1);
  will-change: transform, opacity;
}

@keyframes bubble-rise {
  0% {
    transform: translateY(0) translateX(0) scale(0.6);
    opacity: 0;
  }
  10% {
    opacity: var(--starting-opacity, 0.4);
  }
  50% {
    transform: translateY(-50vh) translateX(var(--drift, 0px)) scale(1);
  }
  90% {
    opacity: 0.2;
  }
  100% {
    transform: translateY(-105vh) translateX(calc(var(--drift, 0px) * -0.4)) scale(0.85);
    opacity: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .bubble { animation: none; opacity: 0; }
}
</style>
