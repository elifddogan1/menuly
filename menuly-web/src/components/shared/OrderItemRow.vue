<script setup>
defineProps({
  item: Object
});
</script>

<template>
  <div class="order-item-row">
    <span>{{ item?.quantity }}x {{ item?.name }}</span>
    <span>{{ item?.note }}</span>
  </div>
</template>

<style scoped>
.order-item-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
}
</style>
