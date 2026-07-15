<script setup>
defineProps({
  visible: Boolean
});
defineEmits(['close']);
</script>

<template>
  <div v-if="visible" class="drawer-overlay" @click="$emit('close')">
    <div class="drawer-content" @click.stop>
      <slot />
    </div>
  </div>
</template>

<style scoped>
.drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  z-index: 1000;
}
.drawer-content {
  width: 100%;
  max-height: 80vh;
  background-color: white;
  border-top-left-radius: 16px;
  border-top-right-radius: 16px;
  padding: 20px;
  overflow-y: auto;
}
</style>
