import apiClient from './apiClient';

export default {
  createPublicOrder(tenantId, orderData) {
    return apiClient.post(`/public/tenants/${tenantId}/orders`, orderData);
  },
  getPublicOrder(tenantId, orderId) {
    return apiClient.get(`/public/tenants/${tenantId}/orders/${orderId}`);
  },
  getPublicOrdersBySession(tenantId, tableSessionId) {
    return apiClient.get(`/public/tenants/${tenantId}/orders/session/${tableSessionId}`);
  },
  getOrders() {
    return apiClient.get('/admin/orders');
  },
  updateOrderStatus(orderId, status) {
    return apiClient.put(`/admin/orders/${orderId}/status`, { status });
  },
  // Tenant Operations (ROLE_TENANT)
  getTenantOrders(params = {}) {
    return apiClient.get('/tenant/orders', { params });
  },
  updateTenantOrderStatus(orderId, status, orderNote = null, cancelReason = null) {
    return apiClient.put(`/tenant/orders/${orderId}`, { status, orderNote, cancelReason });
  }
};
