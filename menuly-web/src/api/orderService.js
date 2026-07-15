import apiClient from './apiClient';

export default {
  createPublicOrder(orderData) {
    return apiClient.post('/public/orders', orderData);
  },
  getOrders() {
    return apiClient.get('/admin/orders');
  },
  updateOrderStatus(orderId, status) {
    return apiClient.put(`/admin/orders/${orderId}/status`, { status });
  }
};
