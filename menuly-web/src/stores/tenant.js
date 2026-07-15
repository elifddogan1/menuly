import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useTenantStore = defineStore('tenant', () => {
  const tenantInfo = ref(null);

  const setTenantInfo = (info) => {
    tenantInfo.value = info;
  };

  return {
    tenantInfo,
    setTenantInfo
  };
});
