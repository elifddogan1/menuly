import apiClient from './apiClient';

export default {
  login(credentials) {
    return apiClient.post('/auth/login', credentials);
  },
  register(tenantAdminData) {
    return apiClient.post('/auth/register', tenantAdminData);
  }
};
