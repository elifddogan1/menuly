import { createRouter, createWebHistory } from 'vue-router';

const routes = [
  // Auth Layout Rotaları
  {
    path: '/auth',
    component: () => import('../layouts/AuthLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'Login',
        component: () => import('../views/auth/LoginView.vue')
      }
    ]
  },
  // Customer QR Menu Rotaları
  {
    path: '/menu/:tenantId',
    component: () => import('../layouts/CustomerLayout.vue'),
    children: [
      {
        path: '',
        name: 'Welcome',
        component: () => import('../views/public/WelcomeView.vue')
      },
      {
        path: 'catalog',
        name: 'Menu',
        component: () => import('../views/public/MenuView.vue')
      },
      {
        path: 'orders',
        name: 'OrdersList',
        component: () => import('../views/public/OrdersView.vue')
      },
      {
        path: 'orders/:orderId',
        name: 'OrderTracking',
        component: () => import('../views/public/OrderTrackingView.vue')
      }
    ]
  },
  // Staff (Şifresiz Dashboards) Rotaları
  {
    path: '/staff',
    component: () => import('../layouts/StaffLayout.vue'),
    children: [
      {
        path: 'waiter',
        name: 'WaiterDashboard',
        component: () => import('../views/staff/WaiterView.vue')
      },
      {
        path: 'kitchen',
        name: 'KitchenDashboard',
        component: () => import('../views/staff/KitchenView.vue')
      },
      {
        path: 'cashier',
        name: 'CashierDashboard',
        component: () => import('../views/staff/CashierView.vue')
      },
      {
        path: 'history',
        name: 'StaffHistory',
        component: () => import('../views/staff/HistoryView.vue')
      }
    ]
  },
  // Admin Panel Rotaları
  {
    path: '/admin',
    component: () => import('../layouts/DashboardLayout.vue'),
    children: [
      {
        path: 'tables',
        name: 'TableManagement',
        component: () => import('../views/admin/TableManagement.vue')
      },
      {
        path: 'menu',
        name: 'MenuManagement',
        component: () => import('../views/admin/MenuManagement.vue')
      },
      {
        path: 'orders',
        name: 'OrderHistory',
        component: () => import('../views/admin/OrderHistory.vue')
      }
    ]
  },
  // Super Admin Rotaları
  {
    path: '/superadmin',
    component: () => import('../layouts/DashboardLayout.vue'),
    children: [
      {
        path: 'tenants',
        name: 'TenantManagement',
        component: () => import('../views/superadmin/TenantManagement.vue')
      }
    ]
  },
  // Fallback
  {
    path: '/:pathMatch(.*)*',
    redirect: '/auth/login'
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;
