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
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}
.drawer-content {
  width: 100%;
  max-width: 448px; /* max-w-md equivalent */
  max-height: 85vh;
  background-color: white;
  border-top-left-radius: 24px;
  border-top-right-radius: 24px;
  padding: 24px 20px;
  overflow-y: auto;
  box-shadow: 0 -10px 25px -5px rgba(0, 0, 0, 0.1);
}
</style>
