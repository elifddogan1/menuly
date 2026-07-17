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
  // Tenant Admin CRUD
  getCategories(params) {
    return apiClient.get('/tenant/categories', { params });
  },
  createCategory(data) {
    return apiClient.post('/tenant/categories', data);
  },
  updateCategory(id, data) {
    return apiClient.put(`/tenant/categories/${id}`, data);
  },
  deleteCategory(id) {
    return apiClient.delete(`/tenant/categories/${id}`);
  },
  getProducts(params) {
    return apiClient.get('/tenant/products', { params });
  },
  createProduct(data) {
    return apiClient.post('/tenant/products', data);
  },
  updateProduct(id, data) {
    return apiClient.put(`/tenant/products/${id}`, data);
  },
  deleteProduct(id) {
    return apiClient.delete(`/tenant/products/${id}`);
  }
};
