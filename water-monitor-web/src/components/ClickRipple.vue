<template>
  <div class="ripple-layer" aria-hidden="true">
    <span
      v-for="r in ripples"
      :key="r.id"
      class="ripple"
      :style="{ left: r.x + 'px', top: r.y + 'px' }"
    />
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue';

const ripples = ref([]);
let cleanup = null;

function spawn(event) {
  // 忽略合成事件（避免 dropdown/popper 误触发）
  if (event.button !== 0) return;
  const id = Date.now() + Math.random();
  ripples.value.push({ id, x: event.clientX, y: event.clientY });
  setTimeout(() => {
    ripples.value = ripples.value.filter((r) => r.id !== id);
  }, 900);
}

onMounted(() => {
  window.addEventListener('click', spawn, { capture: true });
  cleanup = () => window.removeEventListener('click', spawn, { capture: true });
});

onBeforeUnmount(() => cleanup?.());
</script>

<style scoped>
.ripple-layer {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 9999;
}

.ripple {
  position: absolute;
  width: 14px;
  height: 14px;
  margin: -7px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(0, 119, 237, 0.32) 0%, rgba(0, 119, 237, 0) 70%);
  border: 1.5px solid rgba(0, 102, 204, 0.36);
  animation: ripple-expand 820ms cubic-bezier(0.22, 0.61, 0.36, 1) forwards;
}

@keyframes ripple-expand {
  0% {
    transform: scale(0.4);
    opacity: 1;
  }
  60% {
    opacity: 0.9;
  }
  100% {
    transform: scale(34);
    opacity: 0;
    border-color: rgba(0, 119, 237, 0);
  }
}

@media (prefers-reduced-motion: reduce) {
  .ripple { animation: none; opacity: 0; }
}
</style>
