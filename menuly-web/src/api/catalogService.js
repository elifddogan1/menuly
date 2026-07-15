import apiClient from './apiClient';

export default {
  // Public Menu
  getPublicMenu(tenantSlug) {
    return apiClient.get(`/public/catalog/tenant/${tenantSlug}`);
  },
  getPublicProductOptions(productId) {
    return apiClient.get(`/public/catalog/product-options/product/${productId}`);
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
