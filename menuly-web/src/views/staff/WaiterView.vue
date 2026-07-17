<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import tenantService from '../../api/tenantService';
import orderService from '../../api/orderService';
import catalogService from '../../api/catalogService';
import ProductOptionsModal from '../../components/shared/ProductOptionsModal.vue';
import { 
  RotateCw, 
  Check, 
  Clock, 
  Bell, 
  BellRing,
  ChevronLeft, 
  CheckCircle2, 
  Compass,
  AlertCircle,
  Plus,
  Trash2,
  History,
  AlertTriangle,
  ShoppingBag,
  X,
  Search,
  ChefHat,
  ChevronRight,
  Info,
  Hourglass,
  Utensils
} from 'lucide-vue-next';

// State
const tenantId = ref(localStorage.getItem('tenant_id') || '');
const tables = ref([]);
const activeSessions = ref([]);
const orders = ref([]);
const categories = ref([]);
const products = ref([]);
const loading = ref(true);
const refreshing = ref(false);

const activeTab = ref('tables'); // 'tables', 'ready', 'kitchen'
const selectedTable = ref(null);
const selectedSession = ref(null);
const selectedSessionOrders = ref([]);
const loadingOrders = ref(false);

// Order Placement State
const orderDrawerVisible = ref(false);
const orderingTable = ref(null);
const activeBasket = ref([]);
const orderNote = ref('');
const searchQuery = ref('');
const selectedCategory = ref('');

// Product Modifier Modal State
const productModalVisible = ref(false);
const selectedProduct = ref(null);

let pollInterval = null;

const fetchData = async (showRefreshIndicator = false) => {
  if (showRefreshIndicator) refreshing.value = true;
  else loading.value = true;

  try {
    const [tablesRes, sessionsRes, ordersRes] = await Promise.all([
      tenantService.getTables(),
      tenantService.getTenantTableSessions(),
      orderService.getTenantOrders()
    ]);
    tables.value = tablesRes.data;
    activeSessions.value = sessionsRes.data;
    orders.value = ordersRes.data;

    if (selectedTable.value) {
      const updatedSession = activeSessions.value.find(
        s => s.tableId === selectedTable.value.id && s.sessionStatus === 'OPEN'
      );
      if (updatedSession) {
        selectedSession.value = updatedSession;
        fetchSessionOrders(updatedSession.id, true);
      } else {
        closeDetails();
      }
    }
  } catch (err) {
    console.error('Garson verisi yüklenirken hata:', err);
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const fetchCatalog = async () => {
  if (!tenantId.value) return;
  try {
    const [catRes, prodRes] = await Promise.all([
      catalogService.getPublicCategories(tenantId.value),
      catalogService.getPublicProducts(tenantId.value)
    ]);
    categories.value = catRes.data;
    products.value = prodRes.data.filter(p => p.available);
  } catch (err) {
    console.error('Katalog yüklenirken hata oluştu:', err);
  }
};

const fetchSessionOrders = async (sessionId, quiet = false) => {
  if (!quiet) loadingOrders.value = true;
  try {
    const res = await orderService.getTenantOrders({ tableSessionId: sessionId });
    selectedSessionOrders.value = res.data;
  } catch (err) {
    console.error('Oturum siparişleri alınamadı:', err);
  } finally {
    loadingOrders.value = false;
  }
};

const selectTable = (table) => {
  selectedTable.value = table;
  const session = activeSessions.value.find(
    s => s.tableId === table.id && s.sessionStatus === 'OPEN'
  );
  if (session) {
    selectedSession.value = session;
    fetchSessionOrders(session.id);
  } else {
    selectedSession.value = null;
    selectedSessionOrders.value = [];
  }
};

const closeDetails = () => {
  selectedTable.value = null;
  selectedSession.value = null;
  selectedSessionOrders.value = [];
};

const deliverOrder = async (orderId) => {
  try {
    await orderService.updateTenantOrderStatus(orderId, 'DELIVERED');
    await fetchData(true);
  } catch (err) {
    console.error('Sipariş servis edilirken hata oluştu:', err);
    alert('Sipariş servis edilemedi.');
  }
};

const openTableSession = async (tableId) => {
  try {
    await tenantService.createTableSession(tenantId.value, tableId);
    await fetchData(true);
  } catch (err) {
    console.error('Adisyon açılırken hata oluştu:', err);
    alert('Adisyon açılamadı.');
  }
};

const closeTableSession = async () => {
  if (!selectedSession.value) return;
  
  try {
    await tenantService.updateTenantTableSessionStatus(selectedSession.value.id, {
      sessionStatus: 'CLOSED',
      paymentStatus: 'PAID'
    });
    closeDetails();
    await fetchData(true);
  } catch (err) {
    console.error('Masa kapatılamadı:', err);
    alert('Masa kapatılamadı. Lütfen tekrar deneyin.');
  }
};


const startOrderEntry = async (table) => {
  orderingTable.value = table;
  let session = table.session;
  
  if (!session) {
    try {
      const res = await tenantService.createTableSession(tenantId.value, table.id);
      session = res.data;
      await fetchData(true);
    } catch (err) {
      console.error('Adisyon açılırken hata:', err);
      alert('Sipariş girişi için masa adisyonu açılamadı.');
      return;
    }
  }
  
  selectedSession.value = session;
  activeBasket.value = [];
  orderNote.value = '';
  searchQuery.value = '';
  selectedCategory.value = '';
  orderDrawerVisible.value = true;
};

const openProductOptions = (product) => {
  selectedProduct.value = product;
  productModalVisible.value = true;
};

const handleAddToBasket = (configuredItem) => {
  const existingIndex = activeBasket.value.findIndex(item => {
    if (item.id !== configuredItem.id) return false;
    if (item.choices.length !== configuredItem.choices.length) return false;
    return configuredItem.choices.every(c => item.choices.some(ic => ic.valueId === c.valueId));
  });

  if (existingIndex > -1) {
    activeBasket.value[existingIndex].quantity += configuredItem.quantity;
  } else {
    activeBasket.value.push(configuredItem);
  }

  productModalVisible.value = false;
  selectedProduct.value = null;
};

const removeFromBasket = (index) => {
  activeBasket.value.splice(index, 1);
};

const basketTotal = computed(() => {
  return activeBasket.value.reduce((sum, item) => sum + (item.singleItemPrice * item.quantity), 0);
});

const submitWaiterOrder = async () => {
  if (activeBasket.value.length === 0) return;
  const activeSessionId = selectedSession.value?.id;
  if (!activeSessionId) return;

  try {
    const payload = {
      tableSessionId: activeSessionId,
      orderNote: orderNote.value,
      items: activeBasket.value.map(item => ({
        productId: item.id,
        quantity: item.quantity,
        options: item.choices.map(c => ({
          optionValueId: c.valueId
        }))
      }))
    };

    await orderService.createPublicOrder(tenantId.value, payload);
    activeBasket.value = [];
    orderNote.value = '';
    orderDrawerVisible.value = false;
    await fetchData(true);
    if (selectedSession.value) {
      await fetchSessionOrders(selectedSession.value.id);
    }
  } catch (err) {
    console.error('Sipariş oluşturulamadı:', err);
    alert('Sipariş mutfağa iletilemedi.');
  }
};

const filteredProducts = computed(() => {
  let prods = products.value;
  if (selectedCategory.value) {
    prods = prods.filter(p => p.categoryId === selectedCategory.value);
  }
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase();
    prods = prods.filter(p => p.name.toLowerCase().includes(query) || p.description?.toLowerCase().includes(query));
  }
  return prods;
});

const tablesWithStatus = computed(() => {
  return tables.value.map(table => {
    const session = activeSessions.value.find(s => s.tableId === table.id && s.sessionStatus === 'OPEN');
    let hasReadyItems = false;
    let pendingCount = 0;
    let preparingCount = 0;
    let readyCount = 0;
    let sessionTotal = 0;

    if (session) {
      const sessionOrders = orders.value.filter(o => o.tableSessionId === session.id);
      hasReadyItems = sessionOrders.some(o => o.status === 'READY');
      pendingCount = sessionOrders.filter(o => o.status === 'PENDING').length;
      preparingCount = sessionOrders.filter(o => o.status === 'PREPARING').length;
      readyCount = sessionOrders.filter(o => o.status === 'READY').length;

      sessionTotal = sessionOrders
        .filter(o => o.status === 'DELIVERED')
        .reduce((sum, o) => sum + (o.totalAmount || 0), 0);
    }

    return {
      ...table,
      session: session ? { ...session, totalAmount: sessionTotal } : null,
      hasReadyItems,
      pendingCount,
      preparingCount,
      readyCount
    };
  }).sort((a, b) => a.tableNo.localeCompare(b.tableNo, undefined, { numeric: true }));
});

const globalReadyOrders = computed(() => {
  return orders.value
    .filter(o => o.status === 'READY')
    .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));
});

const globalKitchenOrders = computed(() => {
  return orders.value
    .filter(o => o.status === 'PENDING' || o.status === 'PREPARING')
    .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));
});

const globalReadyOrdersCount = computed(() => globalReadyOrders.value.length);

const selectedSessionTotal = computed(() => {
  if (!selectedSessionOrders.value) return 0;
  return selectedSessionOrders.value
    .filter(o => o.status === 'DELIVERED')
    .reduce((sum, o) => sum + (o.totalAmount || 0), 0);
});

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

// Profesyonel Durum Etiketleri
const getStatusLabel = (status) => {
  switch (status) {
    case 'PENDING': return 'Sırada';
    case 'PREPARING': return 'Hazırlanıyor';
    case 'READY': return 'Servis Bekliyor';
    case 'DELIVERED': return 'Teslim Edildi';
    case 'CANCELLED': return 'İptal';
    default: return status;
  }
};

// Göz Yormayan ve Modern Renk Sınıfları
const getStatusClass = (status) => {
  switch (status) {
    case 'PENDING': return 'bg-amber-100/80 text-amber-700 border-amber-200/50';
    case 'PREPARING': return 'bg-indigo-100/80 text-indigo-700 border-indigo-200/50';
    case 'READY': return 'bg-emerald-500 text-white shadow-[0_0_15px_rgba(16,185,129,0.4)] border-transparent glow-pulse';
    case 'DELIVERED': return 'bg-slate-100 text-slate-500 border-slate-200';
    case 'CANCELLED': return 'bg-rose-100 text-rose-700 border-rose-200';
    default: return 'bg-gray-50 text-gray-700';
  }
};

const getElapsedTime = (timeString) => {
  const diffMs = new Date() - new Date(timeString);
  const diffMins = Math.floor(diffMs / 60000);
  return diffMins > 0 ? `${diffMins} dk` : 'Az önce';
};

const getTimerColorClass = (timeString) => {
  const diffMs = new Date() - new Date(timeString);
  const diffMins = Math.floor(diffMs / 60000);
  if (diffMins >= 15) return 'text-rose-600 font-bold';
  if (diffMins >= 8) return 'text-amber-600 font-bold';
  return 'text-slate-500';
};

onMounted(() => {
  fetchData();
  fetchCatalog();
  pollInterval = setInterval(() => {
    fetchData(true);
  }, 5000);
});

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval);
});
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] font-sans text-slate-800 flex flex-col antialiased">
    
    <!-- Header -->
    <header class="bg-white/90 backdrop-blur-md border-b border-slate-200/70 px-6 py-4 flex flex-col md:flex-row items-center justify-between sticky top-0 z-30 shadow-sm gap-4 transition-all">
      <div class="flex items-center gap-3 self-start md:self-auto">
        <div class="p-2.5 bg-slate-900 text-white rounded-xl shadow-md">
          <Utensils class="w-5 h-5" />
        </div>
        <div>
          <h1 class="text-xl font-bold tracking-tight text-slate-900">Servis Paneli</h1>
          <p class="text-[11px] text-slate-500 font-medium tracking-wider">Operasyon & Sipariş Yönetimi</p>
        </div>
      </div>

      <!-- Segmented Control (Tabs) -->
      <div class="flex bg-slate-100 p-1.5 rounded-xl relative select-none w-full max-w-md md:mx-0 shadow-inner">
        <div 
          class="absolute top-1.5 bottom-1.5 rounded-lg bg-white shadow-sm transition-all duration-300 ease-out border border-slate-200/50"
          :style="{
            left: activeTab === 'tables' ? '6px' : activeTab === 'ready' ? 'calc(33.333% + 3px)' : 'calc(66.666%)',
            width: 'calc(33.333% - 6px)'
          }"
        ></div>
        
        <button 
          @click="activeTab = 'tables'"
          class="flex-1 py-2 text-center text-xs font-bold tracking-wide transition-colors duration-200 relative z-10 cursor-pointer"
          :class="activeTab === 'tables' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'"
        >
          Masalar
        </button>
        <button 
          @click="activeTab = 'ready'"
          class="flex-1 py-2 text-center text-xs font-bold tracking-wide transition-colors duration-200 relative z-10 cursor-pointer flex items-center justify-center gap-2"
          :class="activeTab === 'ready' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'"
        >
          Servis Hazır
          <span 
            v-if="globalReadyOrdersCount > 0" 
            class="px-2 py-0.5 text-[10px] font-bold bg-emerald-500 text-white rounded-full leading-none shadow-[0_0_10px_rgba(16,185,129,0.5)] glow-pulse"
          >
            {{ globalReadyOrdersCount }}
          </span>
        </button>
        <button 
          @click="activeTab = 'kitchen'"
          class="flex-1 py-2 text-center text-xs font-bold tracking-wide transition-colors duration-200 relative z-10 cursor-pointer"
          :class="activeTab === 'kitchen' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'"
        >
          Mutfak
        </button>
      </div>
      
      <!-- Refresh Button -->
      <button 
        @click="fetchData(true)" 
        class="p-2.5 bg-white hover:bg-slate-50 rounded-xl text-slate-600 border border-slate-200 transition-all hover:shadow-sm cursor-pointer self-end md:self-auto group"
        title="Yenile"
      >
        <RotateCw :class="['w-5 h-5 group-hover:text-slate-900 transition-colors', refreshing ? 'animate-spin text-slate-900' : '']" />
      </button>
    </header>

    <!-- Workspace -->
    <div class="flex-1 flex flex-col lg:flex-row overflow-hidden">
      
      <!-- Tab 1: Masalar -->
      <main 
        v-if="activeTab === 'tables'"
        :class="[
          'flex-1 p-6 overflow-y-auto transition-all duration-300',
          selectedTable ? 'hidden lg:block lg:w-2/3' : 'block w-full'
        ]"
      >
        <div v-if="loading" class="flex flex-col items-center justify-center py-24">
          <div class="w-10 h-10 border-3 border-slate-200 border-t-slate-800 rounded-full animate-spin mb-4"></div>
          <p class="text-slate-500 font-medium text-sm tracking-wide">Masalar yükleniyor...</p>
        </div>

        <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6 animate-fade-in">
          <!-- %100 Simetrik ve Kırılmaz Masa Kartları -->
          <div 
            v-for="table in tablesWithStatus" 
            :key="table.id"
            class="bg-white border rounded-3xl p-5 flex flex-col h-[230px] transition-all duration-300 relative overflow-hidden group border-b-4 hover:-translate-y-1"
            :class="[
              table.hasReadyItems ? 'border-b-emerald-500 shadow-md shadow-emerald-500/10 border-slate-200' :
              table.session ? 'border-b-indigo-500 shadow-sm hover:shadow-md border-slate-200' : 'border-b-slate-200 shadow-sm hover:shadow-md border-slate-200 opacity-80 hover:opacity-100'
            ]"
          >
            <!-- 1. Üst Kısım: Başlık ve Rozet (Header) -->
            <div class="flex justify-between items-start gap-2 w-full">
              <!-- truncate: Başlığın alt satıra kaymasını engeller. min-w-0 flex taşmalarını önler -->
              <h3 class="text-xl font-bold text-slate-900 truncate min-w-0">Masa {{ table.tableNo }}</h3>
              
              <!-- shrink-0: Rozetin alanını korumasını sağlar, ezilmesini veya alt satıra geçmesini önler -->
              <span 
                class="shrink-0 whitespace-nowrap text-[9px] sm:text-[10px] font-bold px-2.5 py-1 rounded-full border uppercase tracking-wider transition-colors"
                :class="[
                  table.hasReadyItems ? 'bg-emerald-500 text-white border-transparent shadow-[0_0_12px_rgba(16,185,129,0.4)] glow-pulse' :
                  table.session ? 'bg-indigo-50 text-indigo-700 border-indigo-200' : 'bg-slate-50 text-slate-500 border-slate-200'
                ]"
              >
                {{ table.hasReadyItems ? 'Servis Bekliyor' : table.session ? 'Aktif' : 'Boş' }}
              </span>
            </div>

            <!-- 2. Orta Kısım: İçerik (Flex-1 sayesinde tüm boşluğu bu kısım emer) -->
            <div class="flex-1 flex flex-col w-full mt-3 overflow-hidden">
              <div v-if="table.session" class="space-y-3">
                <span class="text-slate-800 font-extrabold text-lg sm:text-xl block">{{ formatCurrency(table.session.totalAmount) }}</span>
                
                <div class="flex flex-wrap items-center gap-2 text-[10px] sm:text-xs font-semibold">
                  <div v-if="table.pendingCount > 0" class="flex items-center gap-1 text-amber-600 bg-amber-50 px-2 py-1 rounded-md border border-amber-100" title="Sırada">
                    <Hourglass class="w-3.5 h-3.5" /> <span>{{ table.pendingCount }}</span>
                  </div>
                  <div v-if="table.preparingCount > 0" class="flex items-center gap-1 text-indigo-600 bg-indigo-50 px-2 py-1 rounded-md border border-indigo-100" title="Hazırlanıyor">
                    <ChefHat class="w-3.5 h-3.5" /> <span>{{ table.preparingCount }}</span>
                  </div>
                  <div v-if="table.readyCount > 0" class="flex items-center gap-1 text-emerald-600 bg-emerald-50 px-2 py-1 rounded-md border border-emerald-100" title="Hazır">
                    <BellRing class="w-3.5 h-3.5" /> <span>{{ table.readyCount }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="text-slate-400 text-xs font-medium mt-1 flex items-center gap-1.5">
                <Utensils class="w-3.5 h-3.5 opacity-50 shrink-0" />
                <span class="truncate">Müşteri bekleniyor...</span>
              </div>
            </div>

            <!-- 3. Alt Kısım: Butonlar (mt-auto sayesinde her zaman en dibe yapışır) -->
            <div class="w-full mt-auto pt-4 border-t border-slate-100 flex gap-2 sm:gap-3">
              <template v-if="!table.session">
                <button
                  @click="openTableSession(table.id)"
                  class="flex-1 py-2 sm:py-2.5 bg-white border border-slate-300 hover:border-slate-400 hover:bg-slate-50 text-slate-700 font-semibold rounded-xl text-[10px] sm:text-xs transition-all cursor-pointer flex items-center justify-center gap-1 active:scale-95"
                >
                  Adisyon
                </button>
                <button
                  @click="startOrderEntry(table)"
                  class="flex-1 py-2 sm:py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold rounded-xl text-[10px] sm:text-xs transition-all cursor-pointer flex items-center justify-center gap-1 shadow-sm active:scale-95"
                >
                  <Plus class="w-3.5 h-3.5 shrink-0" />
                  Sipariş
                </button>
              </template>
              
              <template v-else>
                <button
                  @click="selectTable(table)"
                  class="flex-1 py-2 sm:py-2.5 bg-white border border-slate-200 hover:border-slate-400 hover:bg-slate-50 text-slate-700 font-semibold rounded-xl text-[10px] sm:text-xs transition-all cursor-pointer flex items-center justify-center active:scale-95"
                >
                  Detaylar
                </button>
                <button
                  @click="startOrderEntry(table)"
                  class="flex-1 py-2 sm:py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold rounded-xl text-[10px] sm:text-xs transition-all cursor-pointer flex items-center justify-center gap-1 shadow-sm active:scale-95"
                >
                  <Plus class="w-3.5 h-3.5 shrink-0" />
                  Ekle
                </button>
              </template>
            </div>
          </div>
        </div>
      </main>

      <!-- Sidebar Detailed Adisyon -->
      <aside 
        v-if="activeTab === 'tables'"
        :class="[
          'bg-white border-t lg:border-t-0 lg:border-l border-slate-200 flex flex-col transition-all duration-300',
          selectedTable ? 'flex-1 lg:w-[400px]' : 'hidden lg:flex lg:w-[400px] justify-center items-center p-8 bg-slate-50/50'
        ]"
      >
        <div v-if="!selectedTable" class="text-center max-w-sm py-20 hidden lg:flex flex-col items-center opacity-60">
          <div class="w-20 h-20 bg-white shadow-sm border border-slate-200 rounded-3xl flex items-center justify-center text-slate-400 mb-5">
            <Info class="w-10 h-10" />
          </div>
          <h3 class="text-lg font-bold text-slate-700">Masa Detayları</h3>
          <p class="text-sm text-slate-500 mt-2 leading-relaxed">
            Siparişleri yönetmek, adisyona ürün eklemek veya servis yapmak için sol taraftan bir masa seçin.
          </p>
        </div>

        <div v-else class="w-full h-full flex flex-col justify-between overflow-hidden animate-fade-in-right">
          
          <div class="px-6 py-5 border-b border-slate-200 flex items-center justify-between bg-white">
            <div class="flex items-center gap-3">
              <button @click="closeDetails" class="lg:hidden p-2 hover:bg-slate-100 rounded-xl text-slate-500 cursor-pointer">
                <ChevronLeft class="w-5 h-5" />
              </button>
              <div>
                <h2 class="text-xl font-bold text-slate-900">Masa {{ selectedTable.tableNo }}</h2>
                <p class="text-xs text-slate-500 font-medium mt-0.5">Adisyon & Yönetim</p>
              </div>
            </div>
            <button @click="closeDetails" class="hidden lg:block p-2 hover:bg-slate-100 rounded-xl text-slate-400 cursor-pointer transition-colors">
              <X class="w-5 h-5" />
            </button>
          </div>

          <div class="flex-1 overflow-y-auto p-6 space-y-6 bg-slate-50/50">
            <!-- Tutar Kartı -->
            <div class="bg-white border border-slate-200 shadow-sm rounded-2xl p-5 flex justify-between items-center">
              <div>
                <span class="text-xs text-slate-500 font-medium block mb-1">Ödenecek Tutar</span>
                <span class="text-2xl font-bold text-slate-900">{{ formatCurrency(selectedSessionTotal) }}</span>
              </div>
              <button 
                @click="startOrderEntry(selectedTable)"
                class="px-5 py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold text-sm rounded-xl shadow-sm cursor-pointer active:scale-95 transition-all flex items-center gap-2"
              >
                <Plus class="w-4 h-4" />
                Sipariş
              </button>
            </div>

            <!-- Siparişler -->
            <div v-if="loadingOrders" class="flex flex-col items-center justify-center py-12">
              <div class="w-8 h-8 border-3 border-slate-200 border-t-slate-800 rounded-full animate-spin mb-3"></div>
            </div>
            <div v-else-if="selectedSessionOrders.length === 0" class="text-center py-10 bg-white rounded-2xl border border-slate-200 border-dashed">
              <p class="text-slate-500 text-sm font-medium">Bu masada henüz sipariş bulunmuyor.</p>
            </div>
            <div v-else class="space-y-4">
              <h3 class="text-sm font-bold text-slate-700 flex items-center gap-2">
                <History class="w-4 h-4" /> Sipariş Geçmişi
              </h3>

              <div 
                v-for="order in selectedSessionOrders" 
                :key="order.id"
                class="bg-white border border-slate-200 rounded-2xl p-4 flex flex-col gap-3 shadow-sm transition-all hover:shadow-md"
                :class="{'border-l-4 border-l-emerald-500': order.status === 'READY'}"
              >
                <div class="flex items-center justify-between text-xs font-medium">
                  <span class="text-slate-500 flex items-center gap-1.5">
                    <Clock class="w-3.5 h-3.5" />
                    {{ new Date(order.createdAt).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' }) }}
                  </span>
                  <span :class="['px-2.5 py-1 rounded-md border text-[11px] font-bold tracking-wide', getStatusClass(order.status)]">
                    {{ getStatusLabel(order.status) }}
                  </span>
                </div>

                <div class="space-y-2">
                  <div v-for="item in order.orderItems" :key="item.id" class="text-sm font-semibold text-slate-800 flex justify-between items-start">
                    <span><span class="text-slate-400 mr-1">{{ item.quantity }}x</span> {{ item.productName }}</span>
                  </div>
                  
                  <!-- Notlar -->
                  <div v-if="order.orderNote" class="text-xs text-amber-800 bg-amber-50 p-2.5 rounded-lg border border-amber-100 mt-2 flex items-start gap-2">
                    <AlertCircle class="w-4 h-4 shrink-0" />
                    <span class="italic">"{{ order.orderNote }}"</span>
                  </div>
                </div>

                <button
                  v-if="order.status === 'READY'"
                  @click="deliverOrder(order.id)"
                  class="w-full mt-2 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-xl text-sm transition-all shadow-md shadow-emerald-500/20 cursor-pointer flex items-center justify-center gap-2 active:scale-95"
                >
                  <CheckCircle2 class="w-4 h-4" />
                  Masaya Teslim Et
                </button>
              </div>
            </div>
          </div>

          <div class="p-6 border-t border-slate-200 bg-white flex justify-between items-center gap-4">
            <button 
  v-if="selectedSession"
  @click="closeTableSession" 
  class="flex-1 py-3 bg-white hover:bg-rose-50 text-rose-600 border border-rose-200 font-bold rounded-xl text-sm transition-colors cursor-pointer active:scale-95 flex justify-center items-center gap-2"
>
  Hesabı Kapat
</button>

            <button 
              @click="closeDetails" 
              class="px-6 py-3 bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold rounded-xl text-sm transition-colors cursor-pointer active:scale-95"
            >
              Kapat
            </button>
          </div>
        </div>
      </aside>

      <!-- Tab 2: Servis Bekleyenler -->
      <main v-if="activeTab === 'ready'" class="flex-1 p-6 overflow-y-auto max-w-5xl mx-auto w-full animate-fade-in">
        <div v-if="globalReadyOrders.length === 0" class="text-center py-32 flex flex-col items-center">
          <div class="w-24 h-24 bg-white border border-slate-200 shadow-sm rounded-full flex items-center justify-center text-emerald-500 mx-auto mb-6">
            <CheckCircle2 class="w-12 h-12 opacity-50" />
          </div>
          <h2 class="text-xl font-bold text-slate-700">Her Şey Teslim Edildi!</h2>
          <p class="text-slate-500 font-medium mt-2">Mutfaktan çıkan ve servis bekleyen sipariş bulunmuyor.</p>
        </div>

        <div v-else class="space-y-5">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-lg font-bold text-slate-800 flex items-center gap-2">
              <BellRing class="w-5 h-5 text-emerald-500" />
              Servis Bekleyenler
            </h2>
            <span class="text-sm text-slate-500 font-medium">İlk Gelen Üstte</span>
          </div>

          <div 
            v-for="(order, index) in globalReadyOrders" 
            :key="order.id"
            class="bg-white border-l-4 border-l-emerald-500 border border-slate-200 rounded-2xl p-6 flex flex-col md:flex-row md:items-center justify-between gap-6 shadow-sm hover:shadow-lg transition-all duration-300"
          >
            <div class="flex-1 space-y-3">
              <div class="flex items-center gap-3 flex-wrap">
                <span class="text-xl font-bold text-slate-900">Masa {{ order.tableNo || '?' }}</span>
                <span class="text-[11px] font-bold px-3 py-1 bg-emerald-500 text-white rounded-full tracking-wide shadow-[0_0_10px_rgba(16,185,129,0.3)] glow-pulse">
                  Öncelik #{{ index + 1 }}
                </span>
                <span :class="['text-[12px] font-semibold px-3 py-1 rounded-lg bg-slate-50 border border-slate-100 flex items-center gap-1.5', getTimerColorClass(order.updatedAt)]">
                  <Clock class="w-3.5 h-3.5" />
                  {{ getElapsedTime(order.updatedAt) }}
                </span>
              </div>

              <div class="text-base font-semibold text-slate-700 pl-1 space-y-1">
                <div v-for="item in order.orderItems" :key="item.id" class="flex items-center gap-2">
                  <span class="w-1.5 h-1.5 rounded-full bg-emerald-400"></span>
                  {{ item.quantity }}x {{ item.productName }}
                </div>
              </div>

              <div v-if="order.orderNote" class="bg-amber-50 border border-amber-100 rounded-xl p-3.5 flex items-start gap-3 max-w-2xl mt-2">
                <AlertCircle class="w-5 h-5 text-amber-500 shrink-0" />
                <div>
                  <span class="text-[10px] font-bold uppercase text-amber-700 tracking-wider">Müşteri Notu</span>
                  <p class="text-sm font-medium text-amber-900 mt-0.5">"{{ order.orderNote }}"</p>
                </div>
              </div>
            </div>

            <div class="shrink-0 flex items-center md:pl-6 md:border-l md:border-slate-100">
              <button
                @click="deliverOrder(order.id)"
                class="w-full md:w-auto px-6 py-4 bg-emerald-500 hover:bg-emerald-600 hover:shadow-lg hover:shadow-emerald-500/25 text-white font-bold rounded-xl transition-all duration-300 active:scale-95 cursor-pointer flex items-center justify-center gap-2.5 text-sm"
              >
                <Check class="w-5 h-5" />
                Teslim Et
              </button>
            </div>
          </div>
        </div>
      </main>

      <!-- Tab 3: Mutfak Kuyruğu -->
      <main v-if="activeTab === 'kitchen'" class="flex-1 p-6 overflow-y-auto max-w-5xl mx-auto w-full animate-fade-in">
        <div v-if="globalKitchenOrders.length === 0" class="text-center py-32 flex flex-col items-center">
          <div class="w-24 h-24 bg-white border border-slate-200 shadow-sm rounded-full flex items-center justify-center text-slate-400 mx-auto mb-6">
            <ChefHat class="w-12 h-12 opacity-50" />
          </div>
          <h2 class="text-xl font-bold text-slate-700">Mutfak Rahat!</h2>
          <p class="text-slate-500 font-medium mt-2">Şu an hazırlanan aktif bir sipariş bulunmuyor.</p>
        </div>

<!-- Tab 3: Mutfak Kuyruğu (Yenilenen Premium Tasarım) -->
        <div v-else class="space-y-5 animate-fade-in">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-lg font-bold text-slate-800 flex items-center gap-2">
              <ChefHat class="w-5 h-5 text-indigo-500" />
              Mutfak Kuyruğu
            </h2>
            <span class="text-sm text-slate-500 font-medium">Hazırlık Durumu</span>
          </div>

          <div class="grid gap-5">
            <div 
              v-for="order in globalKitchenOrders" 
              :key="order.id"
              class="bg-white rounded-3xl border border-slate-200 p-5 sm:p-6 flex flex-col md:flex-row md:items-stretch justify-between gap-6 shadow-sm hover:shadow-md transition-all duration-300 relative overflow-hidden group hover:-translate-y-1"
              :class="order.status === 'PREPARING' ? 'border-l-4 border-l-indigo-500' : 'border-l-4 border-l-amber-400'"
            >
              <!-- 1. Sol Kısım: Masa Numarası ve Geçen Süre -->
              <div class="flex flex-row md:flex-col items-center md:items-start justify-between md:justify-start gap-4 min-w-[160px] md:border-r md:border-slate-100 md:pr-6">
                <!-- Masa Numarası Belirteci -->
                <div class="flex flex-col items-center justify-center bg-slate-50 border border-slate-200 rounded-2xl px-5 py-3 w-24 h-24 shrink-0 shadow-inner">
                  <span class="text-[10px] text-slate-500 font-bold uppercase tracking-widest mb-0.5">Masa</span>
                  <span class="text-3xl font-black text-slate-900 tracking-tight">{{ order.tableNo || '?' }}</span>
                </div>
                
                <!-- Durum Rozetleri -->
                <div class="space-y-2 flex-1 w-full flex flex-col items-end md:items-start">
                  <span :class="['px-2.5 py-1 rounded-md border text-[11px] font-bold tracking-wide uppercase w-full text-center md:text-left', getStatusClass(order.status)]">
                    {{ getStatusLabel(order.status) }}
                  </span>
                  <span class="text-xs text-slate-400 font-semibold flex items-center gap-1.5 justify-center md:justify-start w-full">
                    <Clock class="w-3.5 h-3.5" />
                    {{ getElapsedTime(order.createdAt) }} önce
                  </span>
                </div>
              </div>

              <!-- 2. Orta Kısım: Ürün Kartları Grid Yapısı ve Açıklamalar -->
              <div class="flex-1 min-w-0 flex flex-col gap-4">
                <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-3">
                  <div 
                    v-for="item in order.orderItems" 
                    :key="item.id"
                    class="bg-white border border-slate-200 shadow-sm rounded-2xl p-3.5 flex items-start gap-3 hover:border-slate-300 transition-colors"
                  >
                    <!-- Siyah Adet Kutucuğu -->
                    <span class="text-xs font-black text-white bg-slate-900 px-2 py-0.5 rounded-md shrink-0 shadow-sm">
                      {{ item.quantity }}x
                    </span>
                    <span class="text-sm font-bold text-slate-800 leading-snug">
                      {{ item.productName }}
                    </span>
                  </div>
                </div>

                <!-- Sipariş/Müşteri Notu -->
                <div v-if="order.orderNote" class="bg-slate-50 border border-slate-200 rounded-xl p-3.5 flex items-start gap-2.5 w-full mt-auto">
                  <AlertCircle class="w-4 h-4 text-slate-400 shrink-0 mt-0.5" />
                  <div>
                    <span class="text-[10px] font-bold uppercase text-slate-500 tracking-wider block mb-0.5">Açıklama / Özel İstek</span>
                    <p class="text-sm font-medium text-slate-700 italic">"{{ order.orderNote }}"</p>
                  </div>
                </div>
              </div>

            </div>
          </div>
        </div>
      </main>

    </div>

    <!-- POS New Order Drawer -->
    <div v-if="orderDrawerVisible" class="fixed inset-0 z-40 flex justify-end bg-slate-900/40 backdrop-blur-sm transition-all duration-300">
      <div class="bg-white max-w-5xl w-full h-full flex flex-col justify-between shadow-2xl relative animate-slide-in">
        
        <!-- Drawer Header -->
        <div class="px-6 py-5 border-b border-slate-200 flex items-center justify-between bg-white z-10">
          <div class="flex items-center gap-4">
            <button @click="orderDrawerVisible = false" class="p-2.5 hover:bg-slate-100 rounded-xl text-slate-600 cursor-pointer transition-colors border border-slate-200 shadow-sm">
              <ChevronLeft class="w-5 h-5" />
            </button>
            <div>
              <h2 class="text-xl font-bold text-slate-900">Masa {{ orderingTable?.tableNo }} - Yeni Sipariş</h2>
              <p class="text-sm text-slate-500 font-medium mt-0.5">Katalogdan ürün seçin</p>
            </div>
          </div>
          <button @click="orderDrawerVisible = false" class="p-2 hover:bg-slate-100 rounded-xl text-slate-400 cursor-pointer transition-colors">
            <X class="w-6 h-6" />
          </button>
        </div>

        <!-- POS Interface Body -->
        <div class="flex-1 flex flex-col md:flex-row overflow-hidden bg-slate-50">
          
          <!-- Products Catalog -->
          <div class="flex-1 flex flex-col overflow-hidden border-r border-slate-200 p-6 space-y-5 bg-white">
            <div class="flex flex-col gap-4">
              <!-- Search bar -->
              <div class="relative">
                <Search class="absolute left-4 top-3.5 w-5 h-5 text-slate-400" />
                <input 
                  type="text" 
                  v-model="searchQuery" 
                  placeholder="Ürün adı veya açıklama ile ara..." 
                  class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-200 rounded-xl text-sm font-medium outline-none focus:border-slate-800 focus:ring-1 focus:ring-slate-800 transition-all duration-200"
                />
              </div>

              <!-- Categories -->
              <div class="flex gap-2.5 overflow-x-auto pb-2 scrollbar-none">
                <button 
                  @click="selectedCategory = ''"
                  class="px-5 py-2.5 rounded-xl text-sm font-bold tracking-wide border transition-all cursor-pointer whitespace-nowrap"
                  :class="selectedCategory === '' ? 'bg-slate-900 text-white border-transparent shadow-sm' : 'bg-white text-slate-600 border-slate-200 hover:border-slate-300 hover:bg-slate-50'"
                >
                  Tümü
                </button>
                <button 
                  v-for="cat in categories" 
                  :key="cat.id"
                  @click="selectedCategory = cat.id"
                  class="px-5 py-2.5 rounded-xl text-sm font-bold tracking-wide border transition-all cursor-pointer whitespace-nowrap"
                  :class="selectedCategory === cat.id ? 'bg-slate-900 text-white border-transparent shadow-sm' : 'bg-white text-slate-600 border-slate-200 hover:border-slate-300 hover:bg-slate-50'"
                >
                  {{ cat.name }}
                </button>
              </div>
            </div>

            <!-- Products Grid -->
            <div class="flex-1 overflow-y-auto pr-2 pb-6">
              <div v-if="filteredProducts.length === 0" class="text-center py-20">
                <Search class="w-10 h-10 text-slate-300 mx-auto mb-4" />
                <p class="text-slate-500 text-sm font-medium">Aradığınız kriterlere uygun ürün bulunamadı.</p>
              </div>
              <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                <button 
                  v-for="product in filteredProducts" 
                  :key="product.id"
                  @click="openProductOptions(product)"
                  class="p-4 bg-white border border-slate-200 hover:border-slate-800 hover:shadow-md rounded-2xl text-left flex flex-col gap-3 transition-all duration-200 cursor-pointer group"
                >
                  <div class="flex justify-between items-start w-full gap-3">
                    <div class="flex-1">
                      <h4 class="font-bold text-slate-800 text-base group-hover:text-slate-900 transition-colors">{{ product.name }}</h4>
                      <p class="text-slate-500 text-xs mt-1 line-clamp-2 leading-relaxed">{{ product.description }}</p>
                    </div>
                    <img 
                      v-if="product.imageUrl" 
                      :src="product.imageUrl" 
                      class="w-16 h-16 rounded-xl object-cover border border-slate-100 shrink-0"
                    />
                  </div>
                  <div class="mt-auto flex items-center justify-between w-full pt-2 border-t border-slate-100">
                    <span class="text-slate-900 font-extrabold text-sm">{{ formatCurrency(product.price) }}</span>
                    <div class="w-8 h-8 rounded-full bg-slate-50 group-hover:bg-slate-900 flex items-center justify-center transition-colors">
                      <Plus class="w-4 h-4 text-slate-500 group-hover:text-white transition-colors" />
                    </div>
                  </div>
                </button>
              </div>
            </div>
          </div>

          <!-- Basket -->
          <div class="w-full md:w-96 flex flex-col justify-between p-6 bg-white shadow-[-5px_0_15px_rgba(0,0,0,0.02)] z-10">
            <div class="flex-1 flex flex-col overflow-hidden space-y-5">
              <h3 class="text-lg font-bold text-slate-800 flex items-center gap-2">
                <ShoppingBag class="w-5 h-5 text-slate-500" /> Sipariş Özeti
              </h3>

              <div class="flex-1 overflow-y-auto space-y-3 pr-2">
                <div v-if="activeBasket.length === 0" class="text-center py-20 bg-slate-50 rounded-2xl border border-slate-200 border-dashed">
                  <ShoppingBag class="w-8 h-8 text-slate-300 mx-auto mb-3" />
                  <p class="text-slate-500 text-sm font-medium">Sepetiniz şu an boş.</p>
                </div>

                <div 
                  v-for="(item, index) in activeBasket" 
                  :key="index"
                  class="bg-white border border-slate-200 rounded-xl p-3.5 flex justify-between gap-3 hover:border-slate-300 transition-colors"
                >
                  <div class="flex-1">
                    <span class="font-bold text-slate-800 text-sm block">{{ item.name }}</span>
                    <span v-if="item.choices.length" class="text-xs font-medium text-slate-500 block mt-1">
                      {{ item.choices.map(c => c.valueName).join(', ') }}
                    </span>
                    <span class="text-slate-600 text-xs font-bold block mt-2">
                      {{ item.quantity }} x {{ formatCurrency(item.singleItemPrice) }}
                    </span>
                  </div>
                  
                  <div class="flex flex-col justify-between items-end shrink-0">
                    <button 
                      @click="removeFromBasket(index)" 
                      class="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors cursor-pointer"
                    >
                      <Trash2 class="w-4 h-4" />
                    </button>
                    <span class="text-sm font-extrabold text-slate-900 mt-2">
                      {{ formatCurrency(item.singleItemPrice * item.quantity) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- Order Note -->
              <div class="space-y-2 pt-4 border-t border-slate-200">
                <label class="text-xs font-bold text-slate-700 flex items-center gap-1.5">
                  <AlertCircle class="w-4 h-4" /> Sipariş Notu
                </label>
                <textarea 
                  v-model="orderNote" 
                  rows="2" 
                  placeholder="Mutfak için özel istekler..."
                  class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-sm font-medium outline-none focus:border-slate-800 focus:bg-white transition-all resize-none"
                ></textarea>
              </div>
            </div>

            <!-- Submit -->
            <div class="pt-5 border-t border-slate-200 mt-5 space-y-5">
              <div class="flex justify-between items-end">
                <span class="text-sm font-medium text-slate-500">Toplam</span>
                <span class="text-2xl font-black text-slate-900">{{ formatCurrency(basketTotal) }}</span>
              </div>

              <button 
                @click="submitWaiterOrder"
                :disabled="activeBasket.length === 0"
                class="w-full py-4 bg-slate-900 hover:bg-slate-800 disabled:opacity-50 disabled:hover:bg-slate-900 text-white font-bold rounded-xl text-sm shadow-md transition-all cursor-pointer active:scale-95 flex items-center justify-center gap-2"
              >
                <CheckCircle2 class="w-5 h-5" />
                Mutfağa İlet
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Product Options Selector Modal -->
    <ProductOptionsModal
      :visible="productModalVisible"
      :product="selectedProduct"
      layout="modal"
      @close="productModalVisible = false"
      @confirm="handleAddToBasket"
    />

  </div>
</template>

<style scoped>
/* Yumuşak Drawer Giriş Animasyonu */
.animate-slide-in {
  animation: slideIn 0.4s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes slideIn {
  from { transform: translateX(100%); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

/* Sayfa / Tab Geçişi Animasyonları */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
.animate-fade-in-right {
  animation: fadeInRight 0.4s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(10px); }
  to { opacity: 1; transform: translateX(0); }
}

/* Profesyonel Parlama (Glow) Animasyonu - 'Hazır' Durumu İçin */
.glow-pulse {
  animation: glowPulse 2s infinite ease-in-out;
}

@keyframes glowPulse {
  0% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.4); }
  70% { box-shadow: 0 0 0 10px rgba(16, 185, 129, 0); }
  100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

/* Scrollbar Tasarımı (Zarif) */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 10px;
}
::-webkit-scrollbar-thumb:hover {
  background: #94A3B8;
}

/* Hide scrollbar classes */
.scrollbar-none::-webkit-scrollbar {
  display: none;
}
.scrollbar-none {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>