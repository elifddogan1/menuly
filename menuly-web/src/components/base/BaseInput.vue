<script setup>
defineProps({
  modelValue: String,
  label: String,
  type: {
    type: String,
    default: 'text'
  }
});
defineEmits(['update:modelValue']);
</script>

<template>
  <div class="base-input-group">
    <label v-if="label">{{ label }}</label>
    <input
      :type="type"
      :value="modelValue"
      @input="$emit('update:modelValue', $event.target.value)"
      class="base-input"
    />
  </div>
</template>

<style scoped>
.base-input-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 12px;
}
.base-input {
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
}
</style>
