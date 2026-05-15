<template>
  <div
    ref="card"
    class="spotlight"
    :class="{ 'spotlight--lift': lift }"
    @mousemove="onMove"
    @mouseleave="onLeave"
  >
    <div class="spotlight__inner">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

defineProps({
  lift: { type: Boolean, default: true },
});

const card = ref(null);

function onMove(event) {
  const node = card.value;
  if (!node) return;
  const rect = node.getBoundingClientRect();
  const x = event.clientX - rect.left;
  const y = event.clientY - rect.top;
  node.style.setProperty('--mx', `${x}px`);
  node.style.setProperty('--my', `${y}px`);
  node.style.setProperty('--opacity', '1');
}

function onLeave() {
  const node = card.value;
  if (!node) return;
  node.style.setProperty('--opacity', '0');
}
</script>

<style scoped>
.spotlight {
  position: relative;
  isolation: isolate;
  /* 潮水从卡片中流过：左上白 → 右下海蓝雾 + backdrop-blur 模糊背景潮汐 */
  background:
    linear-gradient(125deg,
      rgba(255, 255, 255, 0.92) 0%,
      rgba(255, 255, 255, 0.76) 50%,
      rgba(214, 232, 242, 0.66) 100%
    );
  border: 1px solid var(--glass-border);
  backdrop-filter: saturate(180%) blur(18px);
  -webkit-backdrop-filter: saturate(180%) blur(18px);
  border-radius: 14px;
  overflow: hidden;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    0 1px 2px rgba(15, 41, 69, 0.04);
  transition:
    border-color var(--motion-base) var(--ease-standard),
    box-shadow var(--motion-base) var(--ease-apple),
    transform var(--motion-base) var(--ease-apple);
}

.spotlight--lift:hover {
  border-color: var(--lin-hairline-strong);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    0 1px 2px rgba(15, 41, 69, 0.04),
    0 12px 28px -16px rgba(0, 102, 204, 0.22);
}

.spotlight__inner {
  position: relative;
  z-index: 1;
  padding: 20px;
}

.spotlight::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: radial-gradient(
    320px circle at var(--mx, 50%) var(--my, 50%),
    rgba(0, 119, 237, 0.10),
    transparent 60%
  );
  opacity: var(--opacity, 0);
  transition: opacity 220ms var(--ease-standard);
  pointer-events: none;
  z-index: 0;
}

.spotlight::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: radial-gradient(
    600px circle at var(--mx, 50%) var(--my, 50%),
    rgba(0, 119, 237, 0.04),
    transparent 50%
  );
  opacity: var(--opacity, 0);
  transition: opacity 320ms var(--ease-standard);
  pointer-events: none;
  z-index: 0;
}
</style>
