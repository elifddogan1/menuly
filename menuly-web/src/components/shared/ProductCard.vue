<script setup>
defineProps({
  product: Object
});
</script>

<template>
  <div class="product-card">
    <div class="details">
      <h3>{{ product?.name }}</h3>
      <p>{{ product?.description }}</p>
      <span class="price">{{ product?.price }} TL</span>
    </div>
  </div>
</template>

<style scoped>
.product-card {
  display: flex;
  padding: 12px;
  border-bottom: 1px solid var(--border-color);
}
</style>
