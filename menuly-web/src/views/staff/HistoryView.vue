<script setup>
import { ref, computed, onMounted } from 'vue';
import tenantService from '../../api/tenantService';
import orderService from '../../api/orderService';
import { 
  Calendar, 
  Clock, 
  CreditCard, 
  Banknote, 
  ChevronRight, 
  X, 
  Search, 
  Filter, 
  RefreshCw, 
  AlertCircle,
  Receipt,
  Utensils,
  ChevronDown
} from 'lucide-vue-next';

// State
const sessions = ref([]);
const tables = ref([]);
const loading = ref(false);
const loadingMore = ref(false);
const error = ref(null);

// Pagination
const currentPage = ref(0);
const totalPages = ref(1);
const pageSize = ref(20);

// Filters
const filterTableId = ref('');
const filterSessionStatus = ref('');
const filterPaymentStatus = ref('');
const filterDatePreset = ref('today'); // 'today', 'yesterday', 'week', 'custom', 'all'
const filterStartDate = ref('');
const filterEndDate = ref('');

// Drawer (Detail view)
const selectedSession = ref(null);
const selectedSessionOrders = ref([]);
const loadingOrders = ref(false);
const drawerVisible = ref(false);

// Date Helpers
const getTodayString = () => new Date().toISOString().split('T')[0];
const getYesterdayString = () => {
  const yesterday = new Date();
  yesterday.setDate(yesterday.getDate() - 1);
  return yesterday.toISOString().split('T')[0];
};
const getDaysAgoString = (days) => {
  const date = new Date();
  date.setDate(date.getDate() - days);
  return date.toISOString().split('T')[0];
};

const applyDatePreset = () => {
  if (filterDatePreset.value === 'today') {
    filterStartDate.value = getTodayString();
    filterEndDate.value = getTodayString();
  } else if (filterDatePreset.value === 'yesterday') {
    filterStartDate.value = getYesterdayString();
    filterEndDate.value = getYesterdayString();
  } else if (filterDatePreset.value === 'week') {
    filterStartDate.value = getDaysAgoString(7);
    filterEndDate.value = getTodayString();
  } else if (filterDatePreset.value === 'all') {
    filterStartDate.value = '';
    filterEndDate.value = '';
  }
};

// Fetch data
const fetchTables = async () => {
  try {
    const res = await tenantService.getTables();
    tables.value = res.data.sort((a, b) => a.tableNo.localeCompare(b.tableNo, undefined, { numeric: true }));
  } catch (err) {
    console.error('Masalar yüklenirken hata:', err);
  }
};

const loadSessions = async (page = 0, isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true;
  } else {
    loading.value = true;
    sessions.value = [];
  }
  error.value = null;

  try {
    // Build query params
    const params = {
      page,
      size: pageSize.value
    };

    if (filterTableId.value) params.tableId = filterTableId.value;
    if (filterSessionStatus.value) params.sessionStatus = filterSessionStatus.value;
    if (filterPaymentStatus.value) params.paymentStatus = filterPaymentStatus.value;
    
    // Apply date range
    if (filterDatePreset.value !== 'all') {
      if (filterStartDate.value) params.startDate = filterStartDate.value;
      if (filterEndDate.value) params.endDate = filterEndDate.value;
    }

    const res = await tenantService.searchTenantTableSessions(params);
    const { content, totalPages: pages } = res.data;

    if (isLoadMore) {
      sessions.value = [...sessions.value, ...content];
    } else {
      sessions.value = content;
    }
    
    currentPage.value = page;
    totalPages.value = pages;
  } catch (err) {
    console.error('Adisyon geçmişi yüklenirken hata:', err);
    error.value = 'Adisyon verileri yüklenirken bir hata oluştu.';
  } finally {
    loading.value = false;
    loadingMore.value = false;
  }
};

const handleFilterChange = () => {
  loadSessions(0, false);
};

const handlePresetChange = () => {
  applyDatePreset();
  loadSessions(0, false);
};

const handleResetFilters = () => {
  filterTableId.value = '';
  filterSessionStatus.value = '';
  filterPaymentStatus.value = '';
  filterDatePreset.value = 'today';
  applyDatePreset();
  loadSessions(0, false);
};

const handleLoadMore = () => {
  if (currentPage.value + 1 < totalPages.value) {
    loadSessions(currentPage.value + 1, true);
  }
};

// Detailed view
const handleSelectSession = async (session) => {
  selectedSession.value = session;
  drawerVisible.value = true;
  loadingOrders.value = true;
  selectedSessionOrders.value = [];

  try {
    const res = await orderService.getTenantOrders({ tableSessionId: session.id });
    selectedSessionOrders.value = res.data;
  } catch (err) {
    console.error('Adisyon sipariş detayları alınamadı:', err);
  } finally {
    loadingOrders.value = false;
  }
};

const closeDrawer = () => {
  drawerVisible.value = false;
  selectedSession.value = null;
  selectedSessionOrders.value = [];
};

// Computed: Grouping Day-by-Day
const groupedSessions = computed(() => {
  const groups = {};
  sessions.value.forEach(session => {
    // Format date key (e.g., "17 Temmuz 2026 Cuma")
    const date = new Date(session.createdAt);
    const dateKey = date.toLocaleDateString('tr-TR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      weekday: 'long'
    });

    if (!groups[dateKey]) {
      groups[dateKey] = {
        sessionsList: [],
        dailyTotal: 0
      };
    }
    
    groups[dateKey].sessionsList.push(session);
    groups[dateKey].dailyTotal += Number(session.totalAmount || 0);
  });
  
  // Return array of objects for easier template rendering
  return Object.keys(groups).map(key => ({
    date: key,
    sessionsList: groups[key].sessionsList,
    dailyTotal: groups[key].dailyTotal
  }));
});

// Format Helpers
const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

const formatTime = (timeString) => {
  return new Date(timeString).toLocaleTimeString('tr-TR', {
    hour: '2-digit',
    minute: '2-digit'
  });
};

const getSessionDuration = (session) => {
  const start = new Date(session.createdAt);
  const end = session.sessionStatus === 'CLOSED' ? new Date(session.updatedAt) : new Date();
  const diffMs = end - start;
  const diffMins = Math.floor(diffMs / 60000);
  
  if (diffMins < 60) return `${diffMins} dk`;
  const hrs = Math.floor(diffMins / 60);
  const mins = diffMins % 60;
  return `${hrs} sa ${mins} dk`;
};

// Lifecycle
onMounted(() => {
  fetchTables();
  applyDatePreset();
  loadSessions(0, false);
});
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] font-sans text-slate-800 flex flex-col antialiased">
    <!-- Header -->
    <header class="bg-white/90 backdrop-blur-md border-b border-slate-200/70 px-6 py-4 flex items-center justify-between sticky top-0 z-30 shadow-sm">
      <div class="flex items-center gap-3">
        <div class="p-2.5 bg-slate-900 text-white rounded-xl shadow-md">
          <Receipt class="w-5 h-5" />
        </div>
        <div>
          <h1 class="text-xl font-bold tracking-tight text-slate-900">Adisyon Geçmişi</h1>
          <p class="text-[11px] text-slate-500 font-medium tracking-wider">Geçmişe Dönük Oturum Takibi</p>
        </div>
      </div>
      
      <button 
        @click="loadSessions(0, false)"
        class="flex items-center gap-2 px-4 py-2.5 bg-white hover:bg-slate-50 rounded-xl text-xs font-bold text-slate-600 border border-slate-200 transition-all hover:shadow-sm cursor-pointer group active:scale-95"
      >
        <RefreshCw :class="['w-4 h-4 group-hover:text-slate-900 transition-colors', loading ? 'animate-spin text-slate-900' : '']" />
        <span class="hidden sm:inline">Yenile</span>
      </button>
    </header>

    <!-- Content Workspace -->
    <div class="flex-1 max-w-6xl w-full mx-auto p-4 sm:p-6 space-y-6">
      
      <!-- Premium Filter Bar -->
      <section class="bg-white rounded-3xl border border-slate-200/80 p-5 sm:p-6 shadow-sm space-y-4">
        <div class="flex items-center gap-2 text-slate-900 font-bold border-b border-slate-100 pb-3">
          <Filter class="w-4 h-4 text-slate-500" />
          <span>Filtreleme & Arama</span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <!-- Table selector -->
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Masa</label>
            <div class="relative">
              <select 
                v-model="filterTableId" 
                @change="handleFilterChange"
                class="w-full pl-3 pr-8 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white appearance-none cursor-pointer"
              >
                <option value="">Tüm Masalar</option>
                <option v-for="table in tables" :key="table.id" :value="table.id">
                  Masa {{ table.tableNo }}
                </option>
              </select>
              <ChevronDown class="w-4 h-4 text-slate-400 absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            </div>
          </div>

          <!-- Session status -->
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Adisyon Durumu</label>
            <div class="relative">
              <select 
                v-model="filterSessionStatus" 
                @change="handleFilterChange"
                class="w-full pl-3 pr-8 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white appearance-none cursor-pointer"
              >
                <option value="">Tüm Durumlar</option>
                <option value="OPEN">Aktif (Açık)</option>
                <option value="CLOSED">Kapatılmış</option>
              </select>
              <ChevronDown class="w-4 h-4 text-slate-400 absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            </div>
          </div>

          <!-- Payment status -->
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Ödeme Durumu</label>
            <div class="relative">
              <select 
                v-model="filterPaymentStatus" 
                @change="handleFilterChange"
                class="w-full pl-3 pr-8 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white appearance-none cursor-pointer"
              >
                <option value="">Tüm Ödemeler</option>
                <option value="PAID">Ödendi</option>
                <option value="UNPAID">Ödenmedi</option>
              </select>
              <ChevronDown class="w-4 h-4 text-slate-400 absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            </div>
          </div>

          <!-- Date preset -->
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Tarih Filtresi</label>
            <div class="relative">
              <select 
                v-model="filterDatePreset" 
                @change="handlePresetChange"
                class="w-full pl-3 pr-8 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white appearance-none cursor-pointer"
              >
                <option value="today">Bugün</option>
                <option value="yesterday">Dün</option>
                <option value="week">Son 7 Gün</option>
                <option value="custom">Özel Tarih Aralığı</option>
                <option value="all">Tüm Zamanlar</option>
              </select>
              <ChevronDown class="w-4 h-4 text-slate-400 absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none" />
            </div>
          </div>
        </div>

        <!-- Custom Date Range Fields (Visible only when 'custom' is selected) -->
        <div v-if="filterDatePreset === 'custom'" class="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2 border-t border-slate-100 animate-fade-in">
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Başlangıç Tarihi</label>
            <input 
              type="date" 
              v-model="filterStartDate"
              @change="handleFilterChange"
              class="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white cursor-pointer"
            />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Bitiş Tarihi</label>
            <input 
              type="date" 
              v-model="filterEndDate"
              @change="handleFilterChange"
              class="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-semibold outline-none focus:border-slate-900 focus:bg-white cursor-pointer"
            />
          </div>
        </div>

        <div class="flex justify-end gap-2 pt-2 border-t border-slate-100">
          <button 
            @click="handleResetFilters"
            class="px-4 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs rounded-xl transition-all cursor-pointer active:scale-95"
          >
            Filtreleri Temizle
          </button>
        </div>
      </section>

      <!-- Main Sessions List (Grouped Day-by-Day) -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-24">
        <div class="w-10 h-10 border-3 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
        <p class="text-slate-500 font-semibold text-sm tracking-wide">Kayıtlar yükleniyor...</p>
      </div>

      <div v-else-if="error" class="bg-red-50 text-[#991B1B] border border-red-100 rounded-3xl p-6 text-center shadow-sm">
        <AlertCircle class="w-10 h-10 mx-auto mb-3 text-red-500" />
        <h3 class="font-extrabold text-base mb-1">Veriler Alınamadı</h3>
        <p class="text-xs font-medium">{{ error }}</p>
        <button @click="loadSessions(0, false)" class="mt-4 px-4 py-2 bg-[#991B1B] hover:bg-[#7F1D1D] text-white font-bold text-xs rounded-xl">Tekrar Dene</button>
      </div>

      <div v-else-if="sessions.length === 0" class="text-center py-20 bg-white rounded-3xl border border-slate-200/80 shadow-sm border-dashed">
        <Receipt class="w-12 h-12 text-slate-300 mx-auto mb-4" />
        <h2 class="text-lg font-bold text-slate-700">Kayıt Bulunmamaktadır</h2>
        <p class="text-slate-400 text-xs mt-2 font-medium">Seçilen filtrelere uygun adisyon kaydı bulunamadı.</p>
      </div>

      <div v-else class="space-y-8">
        <!-- Daily groups loop -->
        <div 
          v-for="group in groupedSessions" 
          :key="group.date"
          class="space-y-4"
        >
          <!-- Date Header -->
          <div class="flex items-center justify-between border-b border-slate-200 pb-2">
            <h2 class="text-sm sm:text-base font-extrabold text-slate-800 flex items-center gap-2">
              <Calendar class="w-4.5 h-4.5 text-slate-500" />
              {{ group.date }}
            </h2>
            <span class="text-xs sm:text-sm font-black text-slate-700 bg-slate-100 px-3 py-1 rounded-full">
              Günlük Ciro: {{ formatCurrency(group.dailyTotal) }}
            </span>
          </div>

          <!-- Sessions within this day -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <button 
              v-for="session in group.sessionsList" 
              :key="session.id"
              @click="handleSelectSession(session)"
              class="bg-white border border-slate-200/70 hover:border-slate-400 rounded-3xl p-5 shadow-sm hover:shadow-md transition-all duration-200 text-left flex items-center justify-between cursor-pointer group active:scale-98"
            >
              <div class="space-y-3 min-w-0 flex-1 pr-3">
                <div class="flex items-center gap-2 flex-wrap">
                  <span class="text-base font-black text-slate-900">Masa {{ session.tableNo || '?' }}</span>
                  <span 
                    class="text-[9px] font-bold px-2 py-0.5 rounded-md border uppercase tracking-wider"
                    :class="session.sessionStatus === 'OPEN' ? 'bg-indigo-50 text-indigo-700 border-indigo-100' : 'bg-slate-100 text-slate-500 border-slate-200'"
                  >
                    {{ session.sessionStatus === 'OPEN' ? 'Aktif' : 'Kapalı' }}
                  </span>
                  <span 
                    class="text-[9px] font-bold px-2 py-0.5 rounded-md border uppercase tracking-wider"
                    :class="session.paymentStatus === 'PAID' ? 'bg-emerald-50 text-emerald-700 border-emerald-100' : 'bg-rose-50 text-rose-700 border-rose-100'"
                  >
                    {{ session.paymentStatus === 'PAID' ? 'Ödendi' : 'Ödenmedi' }}
                  </span>
                </div>

                <div class="flex items-center gap-4 text-xs font-semibold text-slate-400">
                  <div class="flex items-center gap-1">
                    <Clock class="w-3.5 h-3.5" />
                    <span>{{ formatTime(session.createdAt) }}</span>
                  </div>
                  <div class="flex items-center gap-1">
                    <Utensils class="w-3.5 h-3.5" />
                    <span>Süre: {{ getSessionDuration(session) }}</span>
                  </div>
                </div>
              </div>

              <!-- Price & Arrow -->
              <div class="shrink-0 flex items-center gap-3 text-right">
                <div>
                  <span class="text-base sm:text-lg font-black text-slate-900 block">{{ formatCurrency(session.totalAmount) }}</span>
                  <span class="text-[9px] text-slate-400 font-bold uppercase tracking-wider">Adisyon Toplamı</span>
                </div>
                <div class="p-1.5 bg-slate-50 group-hover:bg-slate-100 rounded-xl transition-colors text-slate-400 group-hover:text-slate-900">
                  <ChevronRight class="w-4 h-4" />
                </div>
              </div>
            </button>
          </div>
        </div>

        <!-- Load More Pagination Button -->
        <div v-if="currentPage + 1 < totalPages" class="text-center pt-4">
          <button 
            @click="handleLoadMore"
            :disabled="loadingMore"
            class="px-8 py-3.5 bg-white hover:bg-slate-50 disabled:opacity-50 text-slate-800 border border-slate-300 hover:border-slate-400 font-extrabold text-sm rounded-2xl shadow-sm transition-all cursor-pointer active:scale-95 inline-flex items-center gap-2"
          >
            <span v-if="loadingMore" class="w-4 h-4 border-2 border-slate-300 border-t-[#991B1B] rounded-full animate-spin"></span>
            {{ loadingMore ? 'Yükleniyor...' : 'Daha Fazla Yükle' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Detailed Session Drawer -->
    <transition name="slide">
      <aside v-if="drawerVisible && selectedSession" class="fixed inset-0 z-50 flex justify-end">
        <!-- Backdrop -->
        <div @click="closeDrawer" class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm transition-opacity"></div>

        <!-- Drawer Content -->
        <div class="relative w-full max-w-lg bg-white h-full shadow-2xl flex flex-col justify-between overflow-hidden animate-slide-in">
          
          <!-- Drawer Header -->
          <div class="px-6 py-5 border-b border-slate-200 flex items-center justify-between bg-white z-10 shadow-sm">
            <div>
              <div class="flex items-center gap-2">
                <h2 class="text-xl font-bold text-slate-900">Masa {{ selectedSession.tableNo || '?' }} Detayı</h2>
                <span class="w-2 h-2 rounded-full" :class="selectedSession.sessionStatus === 'OPEN' ? 'bg-indigo-500 glow-pulse' : 'bg-slate-400'"></span>
              </div>
              <p class="text-[10px] text-slate-400 font-bold uppercase tracking-wider mt-1">Oturum ID: {{ selectedSession.id.substring(0, 8) }}...</p>
            </div>
            <button @click="closeDrawer" class="p-2 hover:bg-slate-100 rounded-xl text-slate-400 transition-colors cursor-pointer">
              <X class="w-5 h-5" />
            </button>
          </div>

          <!-- Drawer Body -->
          <div class="flex-1 overflow-y-auto p-6 space-y-6 bg-slate-50/50">
            
            <!-- Quick Summary Panel -->
            <div class="bg-white border border-slate-200 shadow-sm rounded-3xl p-5 space-y-3">
              <div class="flex justify-between items-center text-xs font-semibold text-slate-500">
                <span>Açılış Saati:</span>
                <span class="text-slate-800">{{ new Date(selectedSession.createdAt).toLocaleString('tr-TR') }}</span>
              </div>
              <div class="flex justify-between items-center text-xs font-semibold text-slate-500">
                <span>Kapanış Saati:</span>
                <span class="text-slate-800">
                  {{ selectedSession.sessionStatus === 'CLOSED' ? new Date(selectedSession.updatedAt).toLocaleString('tr-TR') : 'Hala Açık' }}
                </span>
              </div>
              <div class="flex justify-between items-center text-xs font-semibold text-slate-500">
                <span>Toplam Süre:</span>
                <span class="text-slate-800">{{ getSessionDuration(selectedSession) }}</span>
              </div>
              <div class="flex justify-between items-center text-xs font-semibold text-slate-500 pt-2 border-t border-slate-100">
                <span>Adisyon Durumu:</span>
                <span :class="['px-2 py-0.5 rounded-md border text-[10px] font-bold uppercase', selectedSession.sessionStatus === 'OPEN' ? 'bg-indigo-50 text-indigo-700 border-indigo-100' : 'bg-slate-100 text-slate-500 border-slate-200']">
                  {{ selectedSession.sessionStatus === 'OPEN' ? 'Aktif (Açık)' : 'Kapatılmış' }}
                </span>
              </div>
            </div>

            <!-- Orders Timeline -->
            <section class="space-y-4">
              <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider flex items-center gap-2">
                <Receipt class="w-4 h-4" /> Sipariş Detayları
              </h3>

              <div v-if="loadingOrders" class="flex flex-col items-center justify-center py-12 bg-white rounded-3xl border border-slate-200">
                <div class="w-8 h-8 border-3 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-3"></div>
                <p class="text-xs text-slate-500 font-semibold">Sipariş detayları yükleniyor...</p>
              </div>

              <div v-else-if="selectedSessionOrders.length === 0" class="text-center py-10 bg-white rounded-3xl border border-slate-200 border-dashed">
                <p class="text-slate-400 text-xs font-medium">Bu oturumda kaydedilmiş sipariş bulunmuyor.</p>
              </div>

              <div v-else class="space-y-4">
                <div 
                  v-for="order in selectedSessionOrders" 
                  :key="order.id"
                  class="bg-white border border-slate-200/80 rounded-3xl p-5 shadow-sm space-y-4"
                >
                  <!-- Order Header -->
                  <div class="flex items-center justify-between text-xs font-semibold">
                    <span class="text-slate-400 flex items-center gap-1">
                      <Clock class="w-3.5 h-3.5" />
                      {{ formatTime(order.createdAt) }}
                    </span>
                    <span 
                      class="px-2.5 py-0.5 rounded-md border text-[10px] font-bold uppercase tracking-wider"
                      :class="[
                        order.status === 'PENDING' ? 'bg-amber-50 text-amber-700 border-amber-100' :
                        order.status === 'PREPARING' ? 'bg-indigo-50 text-indigo-700 border-indigo-100' :
                        order.status === 'READY' ? 'bg-emerald-50 text-emerald-700 border-emerald-100' :
                        order.status === 'DELIVERED' ? 'bg-slate-50 text-slate-500 border-slate-100' : 'bg-rose-50 text-rose-700 border-rose-100'
                      ]"
                    >
                      {{ 
                        order.status === 'PENDING' ? 'Sırada' : 
                        order.status === 'PREPARING' ? 'Hazırlanıyor' : 
                        order.status === 'READY' ? 'Servise Hazır' : 
                        order.status === 'DELIVERED' ? 'Teslim Edildi' : 'İptal'
                      }}
                    </span>
                  </div>

                  <!-- Order Items -->
                  <div class="divide-y divide-slate-100">
                    <div 
                      v-for="item in order.orderItems" 
                      :key="item.id" 
                      class="py-2.5 flex justify-between items-start text-xs font-bold text-slate-800"
                    >
                      <div>
                        <span><span class="text-slate-400 mr-1">{{ item.quantity }}x</span>{{ item.productName }}</span>
                        <!-- Modifier options if any -->
                        <p v-if="item.orderItemOptions && item.orderItemOptions.length" class="text-[10px] text-slate-400 font-medium mt-0.5">
                          {{ item.orderItemOptions.map(opt => opt.valueName).join(', ') }}
                        </p>
                      </div>
                      <span class="text-slate-900">{{ formatCurrency(Number(item.unitPrice) * item.quantity) }}</span>
                    </div>
                  </div>

                  <!-- Order Note -->
                  <div v-if="order.orderNote" class="text-[11px] text-amber-800 bg-amber-50/50 p-2.5 rounded-xl border border-amber-100 flex items-start gap-2 italic">
                    <AlertCircle class="w-3.5 h-3.5 shrink-0 text-amber-600" />
                    <span>"{{ order.orderNote }}"</span>
                  </div>

                  <!-- Order Cancel Reason -->
                  <div v-if="order.status === 'CANCELLED' && order.cancelReason" class="text-[11px] text-rose-800 bg-rose-50/50 p-2.5 rounded-xl border border-rose-100 flex items-start gap-2 italic">
                    <AlertCircle class="w-3.5 h-3.5 shrink-0 text-rose-600" />
                    <span>İptal Nedeni: "{{ order.cancelReason }}"</span>
                  </div>
                </div>
              </div>
            </section>
          </div>

          <!-- Drawer Footer: Financial breakdown -->
          <div class="p-6 border-t border-slate-200 bg-white shadow-[0_-4px_12px_rgba(0,0,0,0.02)] space-y-4">
            <div class="space-y-2">
              <div class="flex justify-between items-center text-xs font-semibold text-slate-400">
                <span>Ödeme Durumu</span>
                <span 
                  class="px-2 py-0.5 rounded-md border text-[10px] font-bold uppercase"
                  :class="selectedSession.paymentStatus === 'PAID' ? 'bg-emerald-50 text-emerald-700 border-emerald-100' : 'bg-rose-50 text-rose-700 border-rose-100'"
                >
                  {{ selectedSession.paymentStatus === 'PAID' ? 'Nakit/Kredi Ödendi' : 'Ödeme Alınmadı' }}
                </span>
              </div>
            </div>

            <div class="flex justify-between items-end pt-2 border-t border-slate-100">
              <span class="text-sm font-bold text-slate-400 uppercase tracking-wider">Adisyon Toplamı</span>
              <span class="text-2xl font-black text-slate-900 tracking-tight">{{ formatCurrency(selectedSession.totalAmount) }}</span>
            </div>
            
            <button 
              @click="closeDrawer"
              class="w-full py-3.5 bg-slate-900 hover:bg-slate-800 text-white font-extrabold text-sm rounded-xl transition-all cursor-pointer active:scale-95"
            >
              Kapat
            </button>
          </div>

        </div>
      </aside>
    </transition>
  </div>
</template>

<style scoped>
/* Page Animations */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Slide Drawer Animation */
.animate-slide-in {
  animation: slideIn 0.35s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
@keyframes slideIn {
  from { transform: translateX(100%); }
  to { transform: translateX(0); }
}

/* Glow effect for active badges */
.glow-pulse {
  animation: glowPulse 2s infinite ease-in-out;
}
@keyframes glowPulse {
  0% { box-shadow: 0 0 0 0 rgba(99, 102, 241, 0.4); }
  70% { box-shadow: 0 0 0 8px rgba(99, 102, 241, 0); }
  100% { box-shadow: 0 0 0 0 rgba(99, 102, 241, 0); }
}

/* Custom Scrollbar for drawer & list */
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 4px;
}
::-webkit-scrollbar-thumb:hover {
  background: #94A3B8;
}
</style>
