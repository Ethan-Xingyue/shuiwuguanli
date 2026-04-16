<template>
  <div ref="chartRef" class="chart-box" :class="sizeClass"></div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import * as echarts from 'echarts';

const props = defineProps({
  option: {
    type: Object,
    required: true,
  },
  size: {
    type: String,
    default: 'standard',
  },
});

const chartRef = ref(null);
const allowedSizes = new Set(['compact', 'standard', 'large']);
const sizeClass = computed(() => {
  const normalized = allowedSizes.has(props.size) ? props.size : 'standard';
  return `chart-box--${normalized}`;
});

let chartInstance;
let resizeObserver;

function render() {
  if (!chartRef.value) {
    return;
  }

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }

  chartInstance.setOption(props.option, true);
}

function resize() {
  chartInstance?.resize();
}

onMounted(() => {
  render();
  window.addEventListener('resize', resize);

  resizeObserver = new ResizeObserver(() => {
    resize();
  });
  resizeObserver.observe(chartRef.value);
});

watch(
  () => props.option,
  () => {
    render();
  },
  { deep: true },
);

watch(
  () => props.size,
  () => {
    resize();
  },
);

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize);
  resizeObserver?.disconnect();
  chartInstance?.dispose();
});
</script>

<style scoped>
.chart-box {
  width: 100%;
  min-height: 12rem;
}

.chart-box--compact {
  height: 10rem;
}

.chart-box--standard {
  height: 17.25rem;
}

.chart-box--large {
  height: 20rem;
}
</style>
