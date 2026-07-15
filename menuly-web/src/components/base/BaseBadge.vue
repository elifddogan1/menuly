<script setup>
defineProps({
  status: String
});
</script>

<template>
  <span class="badge" :class="status">
    <slot />
  </span>
</template>

<style scoped>
.badge {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}
</style>
