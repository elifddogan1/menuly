import { ref } from 'vue';

const activeSession = ref(null);

export function useTableSession() {
  const startSession = (tenantSlug, tableHash) => {
    activeSession.value = { tenantSlug, tableHash };
    localStorage.setItem('table_session', JSON.stringify(activeSession.value));
  };

  const getSession = () => {
    if (!activeSession.value) {
      const stored = localStorage.getItem('table_session');
      if (stored) activeSession.value = JSON.parse(stored);
    }
    return activeSession.value;
  };

  return {
    activeSession,
    startSession,
    getSession
  };
}
