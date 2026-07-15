<script setup>
defineProps({
  severity: {
    type: String,
    default: 'primary'
  }
});
</script>

<template>
  <button class="base-btn" :class="severity">
    <slot />
  </button>
</template>

<style scoped>
.base-btn {
  padding: 8px 16px;
  border-radius: 6px;
  border: none;
  font-weight: 500;
  cursor: pointer;
}
.primary {
  background-color: var(--primary-color);
  color: white;
}
.primary:hover {
  background-color: var(--primary-hover);
}
</style>
