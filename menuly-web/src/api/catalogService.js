import apiClient from './apiClient';

export default {
  // Public Menu
  getPublicCategories(tenantId) {
    return apiClient.get(`/public/tenants/${tenantId}/categories`);
  },
  getPublicProducts(tenantId) {
    return apiClient.get(`/public/tenants/${tenantId}/products`);
  },
  getPublicProductOptions(tenantId, productId) {
    return apiClient.get(`/public/tenants/${tenantId}/product-options/product/${productId}`);
  },
  // Admin CRUD
  getCategories() {
    return apiClient.get('/admin/categories');
  },
  createCategory(data) {
    return apiClient.post('/admin/categories', data);
  },
  getProducts() {
    return apiClient.get('/admin/products');
  },
  createProduct(data) {
    return apiClient.post('/admin/products', data);
  }
};
