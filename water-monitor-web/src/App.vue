<template>
  <router-view v-slot="{ Component }">
    <transition name="view-fade" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
  <ClickRipple />
</template>

<script setup>
import ClickRipple from './components/ClickRipple.vue';
</script>
