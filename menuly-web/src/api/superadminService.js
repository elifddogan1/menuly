import apiClient from './apiClient';

export default {
  getTenants() {
    return apiClient.get('/superadmin/tenants');
  },
  createTenant(data) {
    return apiClient.post('/superadmin/tenants', data);
  }
};
