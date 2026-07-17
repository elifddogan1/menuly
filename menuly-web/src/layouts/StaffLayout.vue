<script setup>
import { useRouter, useRoute } from 'vue-router';
import { 
  Utensils, 
  ChefHat, 
  Receipt, 
  History, 
  LogOut,
  Settings
} from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();

const navItems = [
  {
    name: 'Waiter',
    label: 'Garson',
    path: '/staff/waiter',
    icon: Utensils
  },
  {
    name: 'Kitchen',
    label: 'Mutfak',
    path: '/staff/kitchen',
    icon: ChefHat
  },
  {
    name: 'Cashier',
    label: 'Kasa',
    path: '/staff/cashier',
    icon: Receipt
  },
  {
    name: 'History',
    label: 'Geçmiş',
    path: '/staff/history',
    icon: History
  },
  {
    name: 'Settings',
    label: 'Ayarlar',
    path: '/staff/settings',
    icon: Settings
  }
];

const handleLogout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('tenant_id');
  router.push('/auth/login');
};

const isActive = (path) => {
  return route.path === path;
};
</script>

<template>
  <div class="staff-layout">
    <!-- Desktop Left Sidebar -->
    <aside class="desktop-sidebar">
      <div class="brand">
        <div class="logo-box">M</div>
      </div>
      
      <nav class="nav-links">
        <router-link 
          v-for="item in navItems" 
          :key="item.path" 
          :to="item.path"
          class="nav-btn"
          :class="{ active: isActive(item.path) }"
          :title="item.label"
        >
          <component :is="item.icon" class="nav-icon" />
          <span class="nav-label">{{ item.label }}</span>
        </router-link>
      </nav>

      <button @click="handleLogout" class="logout-btn" title="Çıkış Yap">
        <LogOut class="nav-icon" />
        <span class="nav-label">Çıkış</span>
      </button>
    </aside>

    <!-- Main Content Panel -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- Mobile Bottom Tab Bar -->
    <nav class="mobile-tabbar">
      <router-link 
        v-for="item in navItems" 
        :key="item.path" 
        :to="item.path"
        class="tab-item"
        :class="{ active: isActive(item.path) }"
      >
        <component :is="item.icon" class="tab-icon" />
        <span class="tab-label">{{ item.label }}</span>
      </router-link>
      <button @click="handleLogout" class="tab-item logout-tab">
        <LogOut class="tab-icon" />
        <span class="tab-label">Çıkış</span>
      </button>
    </nav>
  </div>
</template>

<style scoped>
.staff-layout {
  display: flex;
  min-height: 100vh;
  background-color: #F8FAFC;
  flex-direction: row;
}

.main-content {
  flex: 1;
  min-width: 0;
  overflow-y: auto;
  padding-bottom: 70px; /* Space for mobile tab bar */
}

/* Desktop Sidebar Styles */
.desktop-sidebar {
  display: none;
  width: 80px;
  background-color: #0F172A; /* Slate 900 */
  border-right: 1px solid #1E293B;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
  height: 100vh;
  position: sticky;
  top: 0;
  z-index: 50;
  transition: width 0.2s ease-in-out;
}

/* Expanding sidebar on hover for desktop */
@media (min-width: 1024px) {
  .desktop-sidebar {
    display: flex;
  }
}

.brand {
  margin-bottom: 40px;
}

.logo-box {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #EF4444, #991B1B);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 900;
  font-size: 20px;
  box-shadow: 0 4px 12px rgba(153, 27, 27, 0.3);
}

.nav-links {
  display: flex;
  flex-direction: column;
  gap: 16px;
  width: 100%;
  padding: 0 10px;
  flex: 1;
}

.nav-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 60px;
  border-radius: 16px;
  color: #94A3B8; /* Slate 400 */
  text-decoration: none;
  transition: all 0.2s ease;
  cursor: pointer;
  gap: 4px;
}

.nav-btn:hover {
  background-color: #1E293B; /* Slate 800 */
  color: #F8FAFC;
}

.nav-btn.active {
  background-color: #991B1B; /* Deep Red branding */
  color: white;
  box-shadow: 0 4px 12px rgba(153, 27, 27, 0.2);
}

.nav-icon {
  width: 22px;
  height: 22px;
}

.nav-label {
  font-size: 10px;
  font-weight: 700;
}

.logout-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: calc(100% - 20px);
  height: 60px;
  border-radius: 16px;
  color: #FDA4AF; /* Rose 300 */
  background: transparent;
  border: none;
  transition: all 0.2s ease;
  cursor: pointer;
  margin-top: auto;
  gap: 4px;
}

.logout-btn:hover {
  background-color: rgba(244, 63, 94, 0.1);
  color: #F43F5E;
}

/* Mobile Bottom Tab Bar Styles */
.mobile-tabbar {
  display: flex;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 64px;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  border-top: 1px solid #E2E8F0;
  z-index: 40;
  justify-content: space-around;
  align-items: center;
  padding: 4px 8px;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.03);
}

@media (min-width: 1024px) {
  .mobile-tabbar {
    display: none;
  }
  .main-content {
    padding-bottom: 0;
  }
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 100%;
  color: #64748B; /* Slate 500 */
  text-decoration: none;
  transition: all 0.2s ease;
  border: none;
  background: transparent;
  cursor: pointer;
  gap: 3px;
}

.tab-item.active {
  color: #991B1B; /* Active color */
}

.tab-icon {
  width: 20px;
  height: 20px;
}

.tab-label {
  font-size: 10px;
  font-weight: 700;
}

.logout-tab {
  color: #F43F5E;
}
</style>
