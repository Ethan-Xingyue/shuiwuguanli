<template>
  <span ref="el" class="count-up">{{ display }}{{ suffix }}</span>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue';

const props = defineProps({
  to: {
    type: [Number, String],
    required: true,
  },
  duration: {
    type: Number,
    default: 900,
  },
  decimals: {
    type: Number,
    default: 0,
  },
  prefix: {
    type: String,
    default: '',
  },
  suffix: {
    type: String,
    default: '',
  },
});

const el = ref(null);
const display = ref(`${props.prefix}0`);
let frameId = null;

function animate() {
  if (frameId) {
    cancelAnimationFrame(frameId);
  }
  const target = Number(props.to);
  if (Number.isNaN(target)) {
    display.value = `${props.prefix}${props.to}`;
    return;
  }

  const start = performance.now();
  const from = 0;

  const tick = (now) => {
    const elapsed = now - start;
    const t = Math.min(1, elapsed / props.duration);
    const eased = 1 - Math.pow(1 - t, 3);
    const v = from + (target - from) * eased;
    display.value = `${props.prefix}${v.toFixed(props.decimals)}`;
    if (t < 1) {
      frameId = requestAnimationFrame(tick);
    }
  };

  frameId = requestAnimationFrame(tick);
}

onMounted(() => {
  animate();
});

watch(() => props.to, () => {
  animate();
});

onBeforeUnmount(() => {
  if (frameId) cancelAnimationFrame(frameId);
});
</script>

<style scoped>
.count-up {
  font-variant-numeric: tabular-nums;
  font-feature-settings: 'tnum';
}
</style>
