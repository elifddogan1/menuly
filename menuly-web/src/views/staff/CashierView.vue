<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import tenantService from '../../api/tenantService';
import orderService from '../../api/orderService';
import { 
  RotateCw, 
  CreditCard, 
  Banknote, 
  ChevronLeft, 
  AlertCircle, 
  Receipt,
  CheckCircle2,
  Utensils,
  Clock,
  Info,
  History
} from 'lucide-vue-next';

const tables = ref([]);
const activeSessions = ref([]);
const orders = ref([]);
const loading = ref(true);
const refreshing = ref(false);

const selectedTable = ref(null);
const selectedSession = ref(null);
const selectedSessionOrders = ref([]);
const loadingOrders = ref(false);

const paymentMethod = ref('CASH'); // 'CASH' or 'CARD'
const processingCheckout = ref(false);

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
    console.error('Veri yüklenirken hata oluştu:', err);
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const fetchSessionOrders = async (sessionId, quiet = false) => {
  if (!quiet) loadingOrders.value = true;
  try {
    const ordersRes = await orderService.getTenantOrders({ tableSessionId: sessionId });
    selectedSessionOrders.value = ordersRes.data;
  } catch (err) {
    console.error('Siparişler yüklenirken hata oluştu:', err);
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

const tablesWithSessions = computed(() => {
  return tables.value.map(table => {
    const session = activeSessions.value.find(
      s => s.tableId === table.id && s.sessionStatus === 'OPEN'
    );
    let sessionTotal = 0;
    if (session) {
      const sessionOrders = orders.value.filter(o => o.tableSessionId === session.id);
      sessionTotal = sessionOrders
        .filter(o => o.status === 'DELIVERED')
        .reduce((sum, o) => sum + (o.totalAmount || 0), 0);
    }
    return {
      ...table,
      session: session ? { ...session, totalAmount: sessionTotal } : null
    };
  }).sort((a, b) => a.tableNo.localeCompare(b.tableNo, undefined, { numeric: true }));
});

const stackedItems = computed(() => {
  const itemsMap = {};
  selectedSessionOrders.value.forEach(order => {
    if (order.status === 'CANCELLED') return;
    order.orderItems.forEach(item => {
      const optionKeys = (item.orderItemOptions || [])
        .map(opt => opt.valueName)
        .sort()
        .join(', ');
      
      const key = `${item.productId}_${optionKeys}`;
      
      const optionsAddition = (item.orderItemOptions || []).reduce(
        (sum, opt) => sum + Number(opt.additionalPrice || 0), 0
      );
      const finalUnitPrice = Number(item.unitPrice) + optionsAddition;

      if (itemsMap[key]) {
        itemsMap[key].quantity += item.quantity;
        itemsMap[key].totalPrice += finalUnitPrice * item.quantity;
      } else {
        itemsMap[key] = {
          productId: item.productId,
          productName: item.productName,
          unitPrice: finalUnitPrice,
          quantity: item.quantity,
          optionsText: optionKeys,
          totalPrice: finalUnitPrice * item.quantity
        };
      }
    });
  });
  return Object.values(itemsMap);
});

const totalAdisyonAmount = computed(() => {
  return stackedItems.value.reduce((sum, item) => sum + item.totalPrice, 0);
});

const handleCheckout = async () => {
  if (!selectedSession.value) return;
  
  processingCheckout.value = true;
  try {
    await tenantService.updateTenantTableSessionStatus(selectedSession.value.id, {
      sessionStatus: 'CLOSED',
      paymentStatus: 'PAID'
    });
    
    closeDetails();
    await fetchData(true);
  } catch (err) {
    console.error('Ödeme tamamlama hatası:', err);
    alert('Ödeme tamamlanırken bir hata oluştu.');
  } finally {
    processingCheckout.value = false;
  }
};

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

// Profesyonel Durum İsimleri (Garson ekranı ile senkronize)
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

// Profesyonel Renk Kodları (Garson ekranı ile senkronize)
const getStatusClass = (status) => {
  switch (status) {
    case 'PENDING': return 'bg-amber-100/80 text-amber-700 border-amber-200/50';
    case 'PREPARING': return 'bg-indigo-100/80 text-indigo-700 border-indigo-200/50';
    case 'READY': return 'bg-emerald-500 text-white shadow-[0_0_12px_rgba(16,185,129,0.4)] border-transparent glow-pulse';
    case 'DELIVERED': return 'bg-slate-100 text-slate-500 border-slate-200';
    case 'CANCELLED': return 'bg-rose-100 text-rose-700 border-rose-200';
    default: return 'bg-gray-50 text-gray-700';
  }
};

onMounted(() => {
  fetchData();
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
    <!-- Header (Modern & Clean) -->
    <header class="bg-white/90 backdrop-blur-md border-b border-slate-200/70 px-6 py-4 flex items-center justify-between sticky top-0 z-30 shadow-sm transition-all">
      <div class="flex items-center gap-3">
        <div class="p-2.5 bg-slate-900 text-white rounded-xl shadow-md">
          <Receipt class="w-5 h-5" />
        </div>
        <div>
          <h1 class="text-xl font-bold tracking-tight text-slate-900">Kasa Paneli</h1>
          <p class="text-[11px] text-slate-500 font-medium tracking-wider">Tahsilat & Adisyon Yönetimi</p>
        </div>
      </div>
      
      <button 
        @click="fetchData(true)" 
        class="flex items-center gap-2 px-4 py-2.5 bg-white hover:bg-slate-50 rounded-xl text-xs font-bold text-slate-600 border border-slate-200 transition-all hover:shadow-sm cursor-pointer group active:scale-95"
      >
        <RotateCw :class="['w-4 h-4 group-hover:text-slate-900 transition-colors', refreshing ? 'animate-spin text-slate-900' : '']" />
        <span class="hidden sm:inline">Yenile</span>
      </button>
    </header>

    <!-- Main Workspace -->
    <div class="flex-1 flex flex-col lg:flex-row overflow-hidden">
      <!-- Sol Panel: Masalar ve İstatistikler -->
      <main 
        :class="[
          'flex-1 p-6 overflow-y-auto transition-all duration-300',
          selectedTable ? 'hidden lg:block lg:w-2/3' : 'block w-full'
        ]"
      >
        <div v-if="loading" class="flex flex-col items-center justify-center py-24">
          <div class="w-10 h-10 border-3 border-slate-200 border-t-slate-800 rounded-full animate-spin mb-4"></div>
          <p class="text-slate-500 font-medium text-sm tracking-wide">Masalar yükleniyor...</p>
        </div>

        <div v-else class="animate-fade-in">
          <!-- Stats Summary Bar (Responsive Grid) -->
          <div class="grid grid-cols-3 gap-4 sm:gap-6 mb-6">
            <div class="bg-white p-5 rounded-3xl border border-slate-200 shadow-sm flex flex-col justify-between hover:-translate-y-1 transition-transform duration-300">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Toplam Masa</span>
              <span class="text-2xl sm:text-3xl font-black text-slate-900 mt-2">{{ tables.length }}</span>
            </div>
            <div class="bg-white p-5 rounded-3xl border border-slate-200 shadow-sm flex flex-col justify-between hover:-translate-y-1 transition-transform duration-300">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Dolu Masalar</span>
              <span class="text-2xl sm:text-3xl font-black text-indigo-600 mt-2">
                {{ tablesWithSessions.filter(t => t.session).length }}
              </span>
            </div>
            <div class="bg-white p-5 rounded-3xl border border-slate-200 shadow-sm flex flex-col justify-between hover:-translate-y-1 transition-transform duration-300">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Boş Masalar</span>
              <span class="text-2xl sm:text-3xl font-black text-emerald-500 mt-2">
                {{ tablesWithSessions.filter(t => !t.session).length }}
              </span>
            </div>
          </div>

          <!-- Kusursuz Simetrik Masa Grid Yapısı -->
          <div class="grid grid-cols-2 sm:grid-cols-3 xl:grid-cols-4 gap-5">
            <button
              v-for="table in tablesWithSessions"
              :key="table.id"
              @click="selectTable(table)"
              class="bg-white border rounded-3xl p-5 flex flex-col h-[150px] transition-all duration-300 relative overflow-hidden group border-b-4 hover:-translate-y-1 text-left"
              :class="[
                selectedTable?.id === table.id ? 'border-b-slate-900 bg-slate-50 shadow-md ring-2 ring-slate-900/10' : 
                table.session ? 'border-b-indigo-500 shadow-sm hover:shadow-md' : 'border-b-slate-200 shadow-sm opacity-80 hover:opacity-100'
              ]"
            >
              <!-- Üst Kısım: Başlık ve Rozet -->
              <div class="flex justify-between items-start gap-2 w-full">
                <h3 class="text-lg sm:text-xl font-bold text-slate-900 truncate min-w-0">Masa {{ table.tableNo }}</h3>
                <span 
                  class="shrink-0 whitespace-nowrap text-[9px] sm:text-[10px] font-bold px-2.5 py-1 rounded-full border uppercase tracking-wider transition-colors"
                  :class="table.session ? 'bg-indigo-50 text-indigo-700 border-indigo-200' : 'bg-slate-50 text-slate-500 border-slate-200'"
                >
                  {{ table.session ? 'Dolu' : 'Boş' }}
                </span>
              </div>

              <!-- Alt Kısım: Tutar veya Müsait Durumu -->
              <div class="flex-1 flex flex-col justify-end w-full mt-3 overflow-hidden">
                <span v-if="table.session" class="text-xl sm:text-2xl font-black text-slate-900 block truncate group-hover:scale-105 origin-left transition-transform duration-300">
                  {{ formatCurrency(table.session.totalAmount) }}
                </span>
                <span v-else class="text-slate-400 text-xs font-medium flex items-center gap-1.5">
                  <Utensils class="w-3.5 h-3.5 opacity-50 shrink-0" />
                  <span class="truncate">Müsait</span>
                </span>
              </div>
            </button>
          </div>
        </div>
      </main>

      <!-- Sağ Panel: Adisyon Detayları ve Tahsilat -->
      <aside 
        :class="[
          'bg-white border-t lg:border-t-0 lg:border-l border-slate-200 flex flex-col transition-all duration-300',
          selectedTable ? 'flex-1 lg:w-[420px] shadow-2xl lg:shadow-none animate-slide-in lg:animate-none z-40' : 'hidden lg:flex lg:w-[420px] justify-center items-center p-8 bg-slate-50/50'
        ]"
      >
        <!-- Masa Seçilmediğinde (Sadece Masaüstünde Görünür) -->
        <div v-if="!selectedTable" class="text-center max-w-sm py-20 hidden lg:flex flex-col items-center opacity-60">
          <div class="w-20 h-20 bg-white shadow-sm border border-slate-200 rounded-3xl flex items-center justify-center text-slate-400 mb-5">
            <Receipt class="w-10 h-10" />
          </div>
          <h3 class="text-lg font-bold text-slate-700">Adisyon & Tahsilat</h3>
          <p class="text-sm text-slate-500 mt-2 leading-relaxed">
            Müşteri hesabını incelemek ve ödeme tahsil etmek için sol taraftan bir masa seçin.
          </p>
        </div>

        <!-- Adisyon Arayüzü -->
        <div v-else class="w-full h-full flex flex-col justify-between overflow-hidden animate-fade-in-right">
          
          <!-- Adisyon Başlığı -->
          <div class="px-6 py-5 border-b border-slate-200 flex items-center justify-between bg-white z-10 shadow-sm">
            <div class="flex items-center gap-3">
              <button @click="closeDetails" class="lg:hidden p-2.5 hover:bg-slate-100 border border-slate-200 rounded-xl text-slate-600 cursor-pointer shadow-sm">
                <ChevronLeft class="w-5 h-5" />
              </button>
              <div>
                <div class="flex items-center gap-2">
                  <h2 class="text-xl font-bold text-slate-900">Masa {{ selectedTable.tableNo }}</h2>
                  <span v-if="selectedSession" class="w-2 h-2 rounded-full bg-emerald-500 glow-pulse"></span>
                </div>
                <p class="text-xs text-slate-500 font-medium mt-0.5">
                  {{ selectedSession ? 'Adisyon Detayı' : 'Aktif oturum bulunmuyor' }}
                </p>
              </div>
            </div>
          </div>

          <!-- Sipariş Listesi (Scrollable) -->
          <div class="flex-1 overflow-y-auto p-6 space-y-8 bg-slate-50/50">
            <div v-if="!selectedSession" class="text-center py-16 bg-white rounded-3xl border border-slate-200 border-dashed">
              <Info class="w-8 h-8 text-slate-300 mx-auto mb-3" />
              <p class="text-slate-500 font-medium text-sm">Bu masada hesap kapalı.</p>
            </div>

            <div v-else-if="loadingOrders" class="flex flex-col items-center justify-center py-16">
              <div class="w-8 h-8 border-3 border-slate-200 border-t-slate-800 rounded-full animate-spin mb-3"></div>
            </div>

            <div v-else class="space-y-8">
              <!-- Birleştirilmiş (Stacked) Ürünler -->
              <section>
                <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider mb-4 flex items-center gap-2">
                  <Receipt class="w-4 h-4" /> Sipariş Özeti
                </h3>
                
                <div v-if="stackedItems.length === 0" class="text-center py-8 bg-white rounded-2xl border border-slate-200 shadow-sm">
                  <p class="text-slate-400 text-sm font-medium">İptal edilmemiş ürün bulunmuyor.</p>
                </div>
                
                <div v-else class="bg-white border border-slate-200 rounded-2xl overflow-hidden shadow-sm">
                  <div class="divide-y divide-slate-100">
                    <div 
                      v-for="item in stackedItems" 
                      :key="item.productId + item.optionsText"
                      class="p-4 flex items-start justify-between gap-3 hover:bg-slate-50/50 transition-colors"
                    >
                      <div class="flex-1 min-w-0 flex items-start gap-3">
                        <span class="font-extrabold text-xs text-white bg-slate-800 px-2 py-1 rounded-md min-w-[28px] text-center shadow-sm">
                          {{ item.quantity }}x
                        </span>
                        <div>
                          <h4 class="font-bold text-slate-800 text-sm truncate">{{ item.productName }}</h4>
                          <p v-if="item.optionsText" class="text-[11px] text-slate-500 font-medium mt-0.5">
                            {{ item.optionsText }}
                          </p>
                        </div>
                      </div>
                      <div class="text-right shrink-0">
                        <span class="text-sm font-black text-slate-900 block">{{ formatCurrency(item.totalPrice) }}</span>
                        <span class="text-[10px] text-slate-400 font-medium">{{ formatCurrency(item.unitPrice) }} / adet</span>
                      </div>
                    </div>
                  </div>
                </div>
              </section>

              <!-- Sipariş Geçmişi (Timeline) -->
              <section>
                <h3 class="text-xs font-bold text-slate-500 uppercase tracking-wider mb-4 flex items-center gap-2">
                  <History class="w-4 h-4" /> Sipariş Geçmişi
                </h3>
                <div class="space-y-4">
                  <div 
                    v-for="(order, index) in selectedSessionOrders" 
                    :key="order.id" 
                    class="p-4 bg-white border border-slate-200 rounded-2xl shadow-sm hover:shadow-md transition-shadow relative overflow-hidden"
                  >
                    <!-- Status Ribbon -->
                    <div :class="['absolute top-0 left-0 w-1 h-full', getStatusClass(order.status).split(' ')[0]]"></div>

                    <div class="flex items-center justify-between ml-2">
                      <div class="flex items-center gap-2">
                        <span class="text-xs font-bold text-slate-400 flex items-center gap-1.5">
                          <Clock class="w-3.5 h-3.5" />
                          {{ new Date(order.createdAt).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' }) }}
                        </span>
                      </div>
                      <span :class="['text-[10px] font-bold px-2.5 py-1 rounded-md border tracking-wide uppercase', getStatusClass(order.status)]">
                        {{ getStatusLabel(order.status) }}
                      </span>
                    </div>

                    <div class="mt-3 ml-2 space-y-1.5 text-sm font-semibold text-slate-700">
                      <div v-for="item in order.orderItems" :key="item.id" class="flex justify-between items-start gap-2">
                        <span><span class="text-slate-400 mr-1">{{ item.quantity }}x</span>{{ item.productName }}</span>
                        <span class="text-slate-500 font-bold text-xs">{{ formatCurrency(Number(item.unitPrice) * item.quantity) }}</span>
                      </div>
                      <div v-if="order.orderNote" class="text-xs text-amber-800 bg-amber-50 p-2.5 rounded-lg border border-amber-100 mt-2 flex items-start gap-2">
                        <AlertCircle class="w-4 h-4 shrink-0" />
                        <span class="italic">"{{ order.orderNote }}"</span>
                      </div>
                    </div>
                  </div>
                </div>
              </section>

            </div>
          </div>

          <!-- Footer: Tahsilat (Checkout) -->
          <div v-if="selectedSession" class="p-6 border-t border-slate-200 bg-white shadow-[0_-5px_15px_rgba(0,0,0,0.02)] z-10">
            <!-- Tutar -->
            <div class="flex justify-between items-end mb-5">
              <span class="text-sm font-bold text-slate-500 uppercase tracking-wider">Ödenecek Tutar</span>
              <span class="text-3xl font-black text-slate-900 tracking-tight">{{ formatCurrency(totalAdisyonAmount) }}</span>
            </div>

            <!-- Ödeme Yöntemi Seçimi -->
            <div class="flex gap-3 mb-5">
              <button 
                @click="paymentMethod = 'CASH'"
                :class="[
                  'flex-1 py-3.5 border rounded-xl flex flex-col sm:flex-row items-center justify-center gap-2 text-xs sm:text-sm font-bold transition-all cursor-pointer active:scale-95',
                  paymentMethod === 'CASH' 
                    ? 'border-slate-900 bg-slate-900 text-white shadow-md' 
                    : 'border-slate-200 bg-slate-50 text-slate-600 hover:bg-slate-100'
                ]"
              >
                <Banknote class="w-5 h-5" />
                Nakit
              </button>
              <button 
                @click="paymentMethod = 'CARD'"
                :class="[
                  'flex-1 py-3.5 border rounded-xl flex flex-col sm:flex-row items-center justify-center gap-2 text-xs sm:text-sm font-bold transition-all cursor-pointer active:scale-95',
                  paymentMethod === 'CARD' 
                    ? 'border-slate-900 bg-slate-900 text-white shadow-md' 
                    : 'border-slate-200 bg-slate-50 text-slate-600 hover:bg-slate-100'
                ]"
              >
                <CreditCard class="w-5 h-5" />
                Kredi Kartı
              </button>
            </div>

            <!-- Tahsilatı Tamamla Butonu -->
            <button
              @click="handleCheckout"
              :disabled="processingCheckout || stackedItems.length === 0"
              class="w-full py-4 bg-emerald-500 hover:bg-emerald-600 disabled:opacity-50 text-white font-bold text-sm sm:text-base rounded-xl shadow-lg shadow-emerald-500/20 transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer active:scale-95"
            >
              <span v-if="processingCheckout" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
              <CheckCircle2 v-else class="w-5 h-5" />
              {{ processingCheckout ? 'İşleniyor...' : 'Hesabı Kapat & Ödemeyi Al' }}
            </button>
          </div>

        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
/* Yumuşak Drawer Giriş Animasyonu (Mobilde) */
.animate-slide-in {
  animation: slideIn 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
@keyframes slideIn {
  from { transform: translateX(100%); }
  to { transform: translateX(0); }
}

/* Sayfa İçi Element Yükleme Animasyonları */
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

/* Hazır/Aktif Durum Parlaması */
.glow-pulse {
  animation: glowPulse 2s infinite ease-in-out;
}
@keyframes glowPulse {
  0% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.4); }
  70% { box-shadow: 0 0 0 8px rgba(16, 185, 129, 0); }
  100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

/* Zarif Scrollbar */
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