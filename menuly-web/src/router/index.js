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
      },
      // Admin/Settings Routes
      {
        path: 'settings',
        component: () => import('../views/staff/settings/SettingsLayout.vue'),
        meta: { requiresAuth: true, requiresSudo: true },
        children: [
          {
            path: '',
            redirect: '/staff/settings/tables'
          },
          {
            path: 'tables',
            name: 'StaffTableManagement',
            component: () => import('../views/staff/settings/TableManagement.vue')
          },
          {
            path: 'menu',
            name: 'StaffMenuManagement',
            component: () => import('../views/staff/settings/MenuManagement.vue')
          }
        ]
      },
      {
        path: 'settings-verify',
        name: 'SettingsVerify',
        component: () => import('../views/staff/settings/SettingsVerify.vue')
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

router.beforeEach((to, from, next) => {
  // localStorage'dan direkt oku — store hydration race condition'ını önler
  const token = localStorage.getItem('token');
  const isAuthenticated = !!token && token.trim() !== '';
  const isSudoVerified = sessionStorage.getItem('settings_verified') === 'true';

  if (to.meta.requiresAuth && !isAuthenticated) {
    // Giriş yapılmamış — login sayfasına yönlendir
    next({ name: 'Login' });
    return;
  }

  if (to.meta.requiresSudo && !isSudoVerified) {
    // Sudo doğrulaması gerekiyor — hedef korunarak verify sayfasına yönlendir
    next({ name: 'SettingsVerify', query: { redirect: to.fullPath } });
    return;
  }

  // Tüm kontroller geçildi
  next();
});

export default router;
