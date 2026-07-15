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
  }
};
