import apiClient from './apiClient';

export default {
  getTables() {
    return apiClient.get('/admin/tables');
  },
  createTable(data) {
    return apiClient.post('/admin/tables', data);
  },
  generateQrCode(tableId) {
    return apiClient.get(`/admin/tables/${tableId}/qrcode`);
  },
  // Public Customer Operations
  getTableByHash(tenantId, qrHash) {
    return apiClient.get(`/public/tenants/${tenantId}/tables/hash/${qrHash}`);
  },
  createTableSession(tenantId, tableId) {
    return apiClient.post(`/public/tenants/${tenantId}/table-sessions`, { tableId });
  }
};
