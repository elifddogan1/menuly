import { ref, computed } from 'vue';

const cart = ref([]);

export function useCart() {
  const addToCart = (newItem) => {
    const existingIndex = cart.value.findIndex(item => {
      if (item.id !== newItem.id) return false;
      if (item.choices.length !== newItem.choices.length) return false;
      
      const newChoiceValueIds = newItem.choices.map(c => c.valueId).sort();
      const itemChoiceValueIds = item.choices.map(c => c.valueId).sort();
      return newChoiceValueIds.every((val, index) => val === itemChoiceValueIds[index]);
    });

    if (existingIndex !== -1) {
      cart.value[existingIndex].quantity += newItem.quantity;
      cart.value[existingIndex].totalPrice = cart.value[existingIndex].price * cart.value[existingIndex].quantity;
    } else {
      cart.value.push(newItem);
    }
  };

  const updateQuantity = (index, newQty) => {
    if (newQty <= 0) {
      removeFromCart(index);
    } else {
      const item = cart.value[index];
      item.quantity = newQty;
      item.totalPrice = item.price * newQty;
    }
  };

  const removeFromCart = (index) => {
    cart.value.splice(index, 1);
  };

  const clearCart = () => {
    cart.value = [];
  };

  const total = computed(() => {
    return cart.value.reduce((sum, item) => sum + (item.totalPrice || 0), 0);
  });

  return {
    cart,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart,
    total
  };
}
