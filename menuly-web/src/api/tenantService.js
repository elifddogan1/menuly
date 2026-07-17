import apiClient from './apiClient';

export default {
  getTables() {
    return apiClient.get('/tenant/tables');
  },
  createTable(data) {
    return apiClient.post('/tenant/tables', data);
  },
  generateQrCode(tableId) {
    return apiClient.get(`/tenant/tables/${tableId}/qr`);
  },
  // Public Customer Operations
  getTableByHash(tenantId, qrHash) {
    return apiClient.get(`/public/tenants/${tenantId}/tables/hash/${qrHash}`);
  },
  createTableSession(tenantId, tableId) {
    return apiClient.post(`/public/tenants/${tenantId}/table-sessions`, { tableId });
  },
  getPublicTenant(tenantId) {
    return apiClient.get(`/public/tenants/${tenantId}`);
  },
  // Tenant Settings (Admin/Staff Context)
  getTenantSettings() {
    return apiClient.get('/tenant/settings');
  },
  updateTenantSettings(data) {
    return apiClient.put('/tenant/settings', data);
  },
  getTenantTableSessions() {
    return apiClient.get('/tenant/table-sessions');
  },
  searchTenantTableSessions(params) {
    return apiClient.get('/tenant/table-sessions/search', { params });
  },
  updateTenantTableSessionStatus(sessionId, data) {
    return apiClient.put(`/tenant/table-sessions/${sessionId}/status`, data);
  }
};
