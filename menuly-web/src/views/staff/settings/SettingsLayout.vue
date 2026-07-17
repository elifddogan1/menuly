<script setup>
import { useRouter, useRoute } from 'vue-router';
import { LayoutGrid, ClipboardList, Lock, ArrowLeft } from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();

const isActive = (path) => {
  return route.path === path;
};

const handleLock = () => {
  // Yönetici sudo oturumunu sonlandır
  sessionStorage.removeItem('settings_verified');
  // Kasa ekranına güvenle geri yönlendir
  router.push('/staff/cashier');
};

const goBack = () => {
  router.push('/staff/cashier');
};
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] flex flex-col font-sans">
    <!-- Sub Navbar (Küçük Navbar) -->
    <header class="bg-white border-b border-slate-200/80 sticky top-0 z-30 shadow-sm px-6">
      <div class="max-w-6xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-4 py-3 sm:h-16">
        
        <!-- Navigation Links -->
        <nav class="flex items-center gap-1 w-full sm:w-auto overflow-x-auto no-scrollbar">
          <router-link 
            to="/staff/settings/tables"
            class="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all duration-200 cursor-pointer"
            :class="isActive('/staff/settings/tables') ? 'bg-slate-900 text-white shadow-md' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
          >
            <LayoutGrid class="w-4 h-4" />
            <span>Masa Yönetimi</span>
          </router-link>
          
          <router-link 
            to="/staff/settings/menu"
            class="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all duration-200 cursor-pointer"
            :class="isActive('/staff/settings/menu') ? 'bg-slate-900 text-white shadow-md' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
          >
            <ClipboardList class="w-4 h-4" />
            <span>Menü Yönetimi</span>
          </router-link>
        </nav>

        <!-- Right Side Actions -->
        <div class="flex items-center gap-3 shrink-0 ml-auto sm:ml-0">
          <button 
            @click="goBack"
            class="flex items-center gap-2 px-4 py-2 bg-white hover:bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold text-slate-600 transition-all cursor-pointer active:scale-95"
          >
            <ArrowLeft class="w-4 h-4" />
            <span>Geri Dön</span>
          </button>
          
          <button 
            @click="handleLock"
            class="flex items-center gap-2 px-4 py-2 bg-rose-50 hover:bg-rose-100 border border-rose-100 rounded-xl text-xs font-bold text-rose-700 transition-all cursor-pointer active:scale-95 shadow-sm shadow-rose-100/50"
            title="Ayarlar Kilidini Aktifleştir ve Çık"
          >
            <Lock class="w-4 h-4" />
            <span>Ayarları Kilitle</span>
          </button>
        </div>

      </div>
    </header>

    <!-- Sub Content Area -->
    <main class="flex-1 max-w-6xl w-full mx-auto p-4 sm:p-6">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<style scoped>
/* Remove scrollbar for navbar container */
.no-scrollbar::-webkit-scrollbar {
  display: none;
}
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* Page Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
