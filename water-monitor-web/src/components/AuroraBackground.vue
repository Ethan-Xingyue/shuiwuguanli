<template>
  <div class="aurora" :class="{ 'aurora--soft': soft }" aria-hidden="true">
    <div class="aurora__blob aurora__blob--a"></div>
    <div class="aurora__blob aurora__blob--b"></div>
    <div class="aurora__blob aurora__blob--c"></div>
    <div class="aurora__grid"></div>
  </div>
</template>

<script setup>
defineProps({
  soft: { type: Boolean, default: false },
});
</script>

<style scoped>
.aurora {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 0;
  isolation: isolate;
  background:
    radial-gradient(ellipse at 50% 0%, #ffffff 0%, transparent 60%),
    linear-gradient(180deg, #f8fbff 0%, #eef3f9 60%, #e4ecf6 100%);
}

.aurora__blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(110px);
  opacity: 0.6;
  mix-blend-mode: multiply;
  will-change: transform;
  animation: drift 22s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.aurora--soft .aurora__blob {
  opacity: 0.35;
}

.aurora__blob--a {
  width: 560px;
  height: 560px;
  background: radial-gradient(circle, rgba(0, 119, 237, 0.28) 0%, transparent 70%);
  top: -200px;
  left: -160px;
}

.aurora__blob--b {
  width: 480px;
  height: 480px;
  background: radial-gradient(circle, rgba(28, 105, 179, 0.24) 0%, transparent 70%);
  bottom: -180px;
  right: -120px;
  animation-delay: -8s;
}

.aurora__blob--c {
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(47, 130, 203, 0.22) 0%, transparent 70%);
  top: 32%;
  left: 56%;
  animation-delay: -14s;
}

.aurora__grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(15, 41, 69, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 41, 69, 0.06) 1px, transparent 1px);
  background-size: 64px 64px;
  mask-image: radial-gradient(ellipse at center, black 30%, transparent 70%);
  -webkit-mask-image: radial-gradient(ellipse at center, black 30%, transparent 70%);
  opacity: 0.65;
}

@keyframes drift {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(50px, -40px) scale(1.12); }
  66% { transform: translate(-30px, 60px) scale(0.92); }
}

@media (prefers-reduced-motion: reduce) {
  .aurora__blob {
    animation: none;
  }
}
</style>
