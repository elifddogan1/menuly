import { ref, computed } from 'vue';

const cart = ref([]);

export function useCart() {
  const addToCart = (item) => {
    cart.value.push(item);
  };

  const removeFromCart = (index) => {
    cart.value.splice(index, 1);
  };

  const clearCart = () => {
    cart.value = [];
  };

  const total = computed(() => {
    return cart.value.reduce((sum, item) => sum + (item.price || 0), 0);
  });

  return {
    cart,
    addToCart,
    removeFromCart,
    clearCart,
    total
  };
}
