import { ref } from 'vue';

export function useNotification() {
  const notifications = ref([]);

  const addNotification = (message) => {
    notifications.value.push(message);
  };

  return {
    notifications,
    addNotification
  };
}
