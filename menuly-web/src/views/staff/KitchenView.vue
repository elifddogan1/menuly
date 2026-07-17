<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import orderService from '../../api/orderService';
import { 
  RotateCw, 
  Clock, 
  ChefHat, 
  Check, 
  XCircle, 
  AlertTriangle,
  History,
  Hourglass,
  CheckCircle2,
  Utensils,
  BellRing,
  AlertCircle
} from 'lucide-vue-next';

const orders = ref([]);
const loading = ref(true);
const refreshing = ref(false);
const activeTab = ref('active'); // 'active' (PENDING, PREPARING) or 'completed' (READY, DELIVERED, CANCELLED)

// Cancellation modal state
const cancellationModalVisible = ref(false);
const cancellingOrderId = ref(null);
const cancelReason = ref('');

let pollInterval = null;

const fetchOrders = async (showRefreshIndicator = false) => {
  if (showRefreshIndicator) refreshing.value = true;
  else loading.value = true;

  try {
    const response = await orderService.getTenantOrders();
    orders.value = response.data;
  } catch (err) {
    console.error('Mutfak siparişleri yüklenirken hata oluştu:', err);
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const activeOrders = computed(() => {
  return orders.value
    .filter(order => order.status === 'PENDING' || order.status === 'PREPARING')
    .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt)); // FIFO
});

const completedOrders = computed(() => {
  return orders.value
    .filter(order => order.status === 'READY' || order.status === 'DELIVERED' || order.status === 'CANCELLED')
    .sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt)); // Newest first
});

const updateStatus = async (orderId, newStatus) => {
  try {
    await orderService.updateTenantOrderStatus(orderId, newStatus);
    await fetchOrders(true);
  } catch (err) {
    console.error('Sipariş durumu güncellenirken hata:', err);
    alert('Sipariş durumu güncellenemedi.');
  }
};

const confirmCancelOrder = (orderId) => {
  cancellingOrderId.value = orderId;
  cancelReason.value = '';
  cancellationModalVisible.value = true;
};

const handleCancelOrder = async () => {
  if (!cancelReason.value.trim()) {
    alert('Lütfen bir iptal nedeni belirtin.');
    return;
  }

  try {
    await orderService.updateTenantOrderStatus(cancellingOrderId.value, 'CANCELLED', null, cancelReason.value.trim());
    cancellationModalVisible.value = false;
    await fetchOrders(true);
  } catch (err) {
    console.error('Sipariş iptal edilirken hata:', err);
    alert('Sipariş iptal edilemedi.');
  }
};

const getMinutesAgo = (dateStr) => {
  const diffMs = new Date() - new Date(dateStr);
  const diffMins = Math.floor(diffMs / 60000);
  if (diffMins < 1) return 'Şimdi';
  return `${diffMins} dk`;
};

// Profesyonel Geçen Zaman Renklendirmesi
const getElapsedClass = (dateStr) => {
  const diffMs = new Date() - new Date(dateStr);
  const diffMins = Math.floor(diffMs / 60000);
  if (diffMins >= 15) return 'text-rose-700 bg-rose-50 border-rose-200 animate-pulse font-black';
  if (diffMins >= 8) return 'text-amber-700 bg-amber-50 border-amber-200 font-bold';
  return 'text-slate-600 bg-slate-50 border-slate-200 font-semibold';
};

// Ortak Profesyonel Durum İsimleri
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

// Ortak Profesyonel Renk Sınıfları
const getStatusClass = (status) => {
  switch (status) {
    case 'PENDING': return 'bg-amber-100/80 text-amber-700 border-amber-200/50';
    case 'PREPARING': return 'bg-indigo-100/80 text-indigo-700 border-indigo-200/50';
    case 'READY': return 'bg-emerald-50 text-emerald-700 border-emerald-200/50';
    case 'DELIVERED': return 'bg-slate-100 text-slate-500 border-slate-200';
    case 'CANCELLED': return 'bg-rose-100 text-rose-700 border-rose-200';
    default: return 'bg-gray-50 text-gray-700';
  }
};

onMounted(() => {
  fetchOrders();
  pollInterval = setInterval(() => {
    fetchOrders(true);
  }, 5000);
});

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval);
});
</script>

<template>
  <div class="min-h-screen bg-[#F8FAFC] font-sans text-slate-800 flex flex-col antialiased">
    <!-- Premium Header -->
    <header class="sticky top-0 bg-white/90 backdrop-blur-md z-40 px-6 py-4 flex items-center justify-between border-b border-slate-200/70 shadow-sm transition-all">
      <div class="flex items-center gap-3">
        <div class="p-2.5 bg-slate-900 text-white rounded-xl shadow-md">
          <ChefHat class="w-5 h-5" />
        </div>
        <div>
          <h1 class="text-xl font-bold tracking-tight text-slate-900">Mutfak Ekranı (KDS)</h1>
          <p class="text-[11px] text-slate-500 font-medium tracking-wider">Hazırlık & Sipariş Yönetimi</p>
        </div>
      </div>

      <!-- Segmented Control (Tabs) -->
      <div class="hidden sm:flex bg-slate-100 p-1.5 rounded-xl relative select-none w-full max-w-[320px] shadow-inner">
        <div 
          class="absolute top-1.5 bottom-1.5 rounded-lg bg-white shadow-sm transition-all duration-300 ease-out border border-slate-200/50"
          :style="{
            left: activeTab === 'active' ? '6px' : 'calc(50% + 3px)',
            width: 'calc(50% - 9px)'
          }"
        ></div>
        
        <button 
          @click="activeTab = 'active'"
          class="flex-1 py-2 text-center text-xs font-bold tracking-wide transition-colors duration-200 relative z-10 cursor-pointer flex items-center justify-center gap-2"
          :class="activeTab === 'active' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'"
        >
          Aktif
          <span 
            v-if="activeOrders.length > 0" 
            class="px-2 py-0.5 text-[10px] font-bold bg-slate-900 text-white rounded-full leading-none"
          >
            {{ activeOrders.length }}
          </span>
        </button>
        <button 
          @click="activeTab = 'completed'"
          class="flex-1 py-2 text-center text-xs font-bold tracking-wide transition-colors duration-200 relative z-10 cursor-pointer"
          :class="activeTab === 'completed' ? 'text-slate-900' : 'text-slate-500 hover:text-slate-700'"
        >
          Geçmiş
        </button>
      </div>

      <!-- Refresh Button -->
      <button 
        @click="fetchOrders(true)" 
        class="flex items-center gap-2 px-4 py-2.5 bg-white hover:bg-slate-50 rounded-xl text-xs font-bold text-slate-600 border border-slate-200 transition-all hover:shadow-sm cursor-pointer group active:scale-95"
      >
        <RotateCw :class="['w-4 h-4 group-hover:text-slate-900 transition-colors', refreshing ? 'animate-spin text-slate-900' : '']" />
        <span class="hidden sm:inline">Yenile</span>
      </button>
    </header>

    <!-- Mobile Tabs (Visible only on small screens) -->
    <div class="sm:hidden px-4 pt-4 pb-2 bg-white border-b border-slate-200 flex gap-2">
      <button 
        @click="activeTab = 'active'"
        class="flex-1 py-3 text-xs font-bold rounded-xl transition-colors flex justify-center items-center gap-2"
        :class="activeTab === 'active' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600'"
      >
        Aktif <span v-if="activeOrders.length > 0" class="bg-white/20 px-2 py-0.5 rounded-full">{{ activeOrders.length }}</span>
      </button>
      <button 
        @click="activeTab = 'completed'"
        class="flex-1 py-3 text-xs font-bold rounded-xl transition-colors"
        :class="activeTab === 'completed' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600'"
      >
        Geçmiş
      </button>
    </div>

    <!-- Main Board Area -->
    <main class="flex-1 p-4 sm:p-6 overflow-y-auto max-w-7xl mx-auto w-full">
      <div v-if="loading" class="flex flex-col items-center justify-center py-24">
        <div class="w-10 h-10 border-3 border-slate-200 border-t-slate-800 rounded-full animate-spin mb-4"></div>
        <p class="text-slate-500 font-medium text-sm tracking-wide">Mutfak siparişleri yükleniyor...</p>
      </div>

      <div v-else class="animate-fade-in">
        
        <!-- Tab 1: Aktif Siparişler -->
        <div v-if="activeTab === 'active'">
          <div v-if="activeOrders.length === 0" class="flex flex-col items-center justify-center py-32 text-center opacity-70">
            <div class="w-24 h-24 bg-white border border-slate-200 shadow-sm rounded-full flex items-center justify-center text-slate-400 mb-6">
              <CheckCircle2 class="w-12 h-12" />
            </div>
            <h3 class="text-xl font-bold text-slate-800">Tüm Siparişler Hazır!</h3>
            <p class="text-sm text-slate-500 mt-2 max-w-sm font-medium">Mutfakta bekleyen sipariş yok. Yeni siparişler geldiğinde ekran otomatik güncellenecektir.</p>
          </div>

          <!-- Yüksek Okunabilirlikli KDS Grid/List Yapısı -->
          <div v-else class="grid gap-5">
            <div 
              v-for="(order, index) in activeOrders" 
              :key="order.id"
              class="bg-white rounded-3xl border border-slate-200 p-5 sm:p-6 flex flex-col lg:flex-row lg:items-stretch justify-between gap-6 shadow-sm hover:shadow-md transition-all duration-300 relative overflow-hidden group hover:-translate-y-1"
              :class="order.status === 'PENDING' ? 'border-l-4 border-l-amber-400' : 'border-l-4 border-l-indigo-500'"
            >
              
              <!-- 1. Sol Sütun: Masa & Durum (Sabit Genişlik) -->
              <div class="flex flex-row lg:flex-col items-center lg:items-start justify-between lg:justify-start gap-4 min-w-[180px] lg:border-r lg:border-slate-100 lg:pr-6">
                <!-- Masa Numarası Blogu -->
                <div class="flex flex-col items-center justify-center bg-slate-50 border border-slate-200 rounded-2xl px-6 py-4 w-28 h-28 shrink-0 shadow-inner">
                  <span class="text-[10px] text-slate-500 font-bold uppercase tracking-widest mb-1">Masa</span>
                  <span class="text-4xl font-black text-slate-900 tracking-tight">{{ order.tableNo || '?' }}</span>
                </div>
                
                <!-- Durum Bilgileri -->
                <div class="space-y-2.5 flex-1 w-full flex flex-col items-end lg:items-start">
                  <span :class="['px-3 py-1.5 rounded-lg border text-xs font-bold tracking-wide w-full text-center lg:text-left', getStatusClass(order.status)]">
                    <span v-if="order.status === 'PENDING'" class="flex items-center justify-center lg:justify-start gap-1.5"><Hourglass class="w-3.5 h-3.5" /> Sırada (#{{ index + 1 }})</span>
                    <span v-if="order.status === 'PREPARING'" class="flex items-center justify-center lg:justify-start gap-1.5"><ChefHat class="w-3.5 h-3.5" /> Hazırlanıyor</span>
                  </span>
                  
                  <div :class="['flex items-center justify-center lg:justify-start gap-1.5 px-3 py-1.5 rounded-lg text-xs border w-full', getElapsedClass(order.createdAt)]">
                    <Clock class="w-4 h-4" />
                    <span>{{ getMinutesAgo(order.createdAt) }}</span>
                  </div>
                </div>
              </div>

              <!-- 2. Orta Sütun: Sipariş Kalemleri & Notlar (Esnek Alan) -->
              <div class="flex-1 min-w-0 flex flex-col gap-4">
                <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-3">
                  <div 
                    v-for="item in order.orderItems" 
                    :key="item.id"
                    class="bg-white border border-slate-200 shadow-sm rounded-2xl p-4 flex flex-col gap-2 hover:border-slate-300 transition-colors"
                  >
                    <div class="flex items-start gap-3">
                      <!-- Modern Miktar Belirteci -->
                      <span class="text-sm font-black text-white bg-slate-900 px-2.5 py-1 rounded-md shrink-0 shadow-sm">
                        {{ item.quantity }}x
                      </span>
                      <span class="text-base font-bold text-slate-800 leading-snug mt-0.5">
                        {{ item.productName }}
                      </span>
                    </div>
                    <!-- Seçenekler Listesi -->
                    <ul v-if="item.orderItemOptions?.length" class="pl-11 text-xs font-medium text-slate-500 space-y-1">
                      <li v-for="opt in item.orderItemOptions" :key="opt.id" class="flex items-center gap-1.5">
                        <span class="w-1 h-1 rounded-full bg-slate-300"></span>
                        {{ opt.optionTitle }}: <span class="text-slate-900 font-bold">{{ opt.valueName }}</span>
                      </li>
                    </ul>
                  </div>
                </div>

                <!-- Çarpıcı Müşteri Notu -->
                <div v-if="order.orderNote" class="bg-amber-50 border border-amber-200 rounded-xl p-4 flex items-start gap-3 w-full mt-auto">
                  <AlertCircle class="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
                  <div>
                    <span class="text-[10px] font-bold uppercase text-amber-800 tracking-wider block mb-0.5">Müşteri Notu / Özel İstek</span>
                    <p class="text-sm font-semibold text-amber-950 italic">"{{ order.orderNote }}"</p>
                  </div>
                </div>
              </div>

              <!-- 3. Sağ Sütun: Aksiyon Butonları -->
              <div class="flex flex-row lg:flex-col items-center lg:items-stretch gap-3 lg:border-l lg:border-slate-100 lg:pl-6 shrink-0 pt-4 lg:pt-0 border-t lg:border-t-0 border-slate-100">
                <!-- Hazırlamaya Başla -->
                <button
                  v-if="order.status === 'PENDING'"
                  @click="updateStatus(order.id, 'PREPARING')"
                  class="flex-1 lg:flex-none w-full px-6 py-4 lg:py-6 bg-slate-900 hover:bg-slate-800 text-white font-bold rounded-2xl transition-all duration-200 active:scale-95 cursor-pointer flex flex-col items-center justify-center gap-2 text-sm shadow-md"
                >
                  <ChefHat class="w-6 h-6" />
                  <span>Hazırlamaya Başla</span>
                </button>
                
                <!-- Hazırlandı (Zil) -->
                <button
                  v-if="order.status === 'PREPARING'"
                  @click="updateStatus(order.id, 'READY')"
                  class="flex-1 lg:flex-none w-full px-6 py-4 lg:py-6 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-2xl transition-all duration-200 active:scale-95 cursor-pointer flex flex-col items-center justify-center gap-2 text-sm shadow-lg shadow-emerald-500/20"
                >
                  <BellRing class="w-6 h-6" />
                  <span>Sipariş Hazır</span>
                </button>

                <!-- İptal Et -->
                <button 
                  @click="confirmCancelOrder(order.id)"
                  class="p-4 lg:mt-auto border border-slate-200 bg-white hover:bg-rose-50 text-slate-400 hover:text-rose-600 hover:border-rose-200 rounded-2xl transition-all duration-200 cursor-pointer active:scale-95 flex items-center justify-center"
                  title="Siparişi İptal Et"
                >
                  <XCircle class="w-6 h-6" />
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Tab 2: Geçmiş Siparişler -->
        <div v-if="activeTab === 'completed'" class="animate-fade-in-right">
          <div v-if="completedOrders.length === 0" class="text-center py-24 opacity-70">
            <History class="w-16 h-16 text-slate-300 mx-auto mb-4" />
            <p class="text-slate-500 font-bold text-sm tracking-wide">Geçmiş işlem bulunmuyor.</p>
          </div>

          <div v-else class="max-w-5xl mx-auto space-y-4">
            <h2 class="text-xs font-bold text-slate-500 uppercase tracking-wider flex items-center gap-2 mb-6">
              <History class="w-4 h-4" />
              Son Servis Edilen & İptal Edilenler
            </h2>

            <div 
              v-for="order in completedOrders" 
              :key="order.id"
              class="bg-white border border-slate-200 rounded-2xl p-5 sm:p-6 flex flex-col md:flex-row md:items-center justify-between gap-5 shadow-sm hover:shadow-md transition-all duration-300"
            >
              <div class="flex-1 space-y-3">
                <div class="flex items-center gap-3 flex-wrap">
                  <span class="text-xl font-bold text-slate-900">Masa {{ order.tableNo || '?' }}</span>
                  <span :class="['px-3 py-1 rounded-md border text-[11px] font-bold tracking-wide uppercase', getStatusClass(order.status)]">
                    {{ getStatusLabel(order.status) }}
                  </span>
                  <span class="text-xs text-slate-400 font-semibold flex items-center gap-1.5">
                    <Clock class="w-3.5 h-3.5" />
                    {{ new Date(order.updatedAt).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' }) }}
                  </span>
                </div>
                
                <!-- Food items string -->
                <div class="text-sm text-slate-700 font-medium">
                  {{ order.orderItems.map(item => `${item.quantity}x ${item.productName}`).join(', ') }}
                </div>

                <!-- Cancel Reason Info -->
                <div v-if="order.status === 'CANCELLED' && order.cancelReason" class="bg-rose-50 border border-rose-100 rounded-xl p-3 flex items-start gap-2.5 max-w-xl">
                  <AlertCircle class="w-4 h-4 text-rose-500 shrink-0 mt-0.5" />
                  <div>
                    <span class="text-[10px] font-bold uppercase text-rose-800 tracking-wider">İptal Gerekçesi</span>
                    <p class="text-sm font-semibold text-rose-900 mt-0.5">"{{ order.cancelReason }}"</p>
                  </div>
                </div>
              </div>

              <!-- Geri Al Butonu -->
              <div class="flex items-center shrink-0 md:border-l md:border-slate-100 md:pl-5">
                <button
                  @click="updateStatus(order.id, 'PREPARING')"
                  class="w-full md:w-auto px-5 py-3 bg-white border border-slate-200 hover:border-slate-400 hover:bg-slate-50 text-slate-700 font-bold text-xs rounded-xl transition-all cursor-pointer active:scale-95 flex items-center justify-center gap-2"
                >
                  <RotateCw class="w-4 h-4" />
                  Hazırlamaya Geri Al
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Cancellation Dialog Modal (Profesyonelleştirilmiş) -->
    <div v-if="cancellationModalVisible" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/40 backdrop-blur-sm transition-all duration-300">
      <div class="bg-white rounded-[24px] max-w-md w-full p-7 shadow-2xl border border-slate-100 animate-slide-in">
        
        <div class="flex flex-col items-center text-center mb-6">
          <div class="w-16 h-16 bg-rose-50 rounded-full flex items-center justify-center text-rose-500 mb-4 shadow-sm border border-rose-100">
            <AlertTriangle class="w-8 h-8" />
          </div>
          <h3 class="text-xl font-bold text-slate-900">Siparişi İptal Et</h3>
          <p class="text-sm text-slate-500 font-medium mt-2 leading-relaxed">
            Bu siparişi iptal etmek üzeresiniz. Lütfen takip amacıyla geçerli bir iptal nedeni belirtin.
          </p>
        </div>

        <!-- Preset Reason Buttons -->
        <div class="grid grid-cols-2 gap-3 mb-5">
          <button 
            v-for="reason in ['Eksik Malzeme', 'Hatalı Sipariş', 'Müşteri İsteği', 'Gecikme']" 
            :key="reason"
            @click="cancelReason = reason"
            type="button"
            class="px-4 py-3 text-xs font-bold rounded-xl border transition-all duration-200 cursor-pointer"
            :class="cancelReason === reason ? 'bg-slate-900 border-slate-900 text-white shadow-md' : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50 hover:border-slate-300'"
          >
            {{ reason }}
          </button>
        </div>

        <!-- Custom Reason Input -->
        <div class="space-y-2 mb-8">
          <label class="text-xs font-bold text-slate-700">Diğer Neden / Detay</label>
          <textarea 
            v-model="cancelReason" 
            rows="3" 
            placeholder="İptal nedenini detaylıca yazın..."
            class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-sm font-medium outline-none focus:border-slate-800 focus:bg-white transition-all duration-200 resize-none"
          ></textarea>
        </div>

        <!-- Action Buttons -->
        <div class="flex gap-3">
          <button 
            @click="cancellationModalVisible = false" 
            class="flex-1 py-3.5 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 font-bold text-sm rounded-xl transition-colors cursor-pointer active:scale-95"
          >
            Vazgeç
          </button>
          <button 
            @click="handleCancelOrder" 
            :disabled="!cancelReason.trim()"
            class="flex-1 py-3.5 bg-rose-500 hover:bg-rose-600 disabled:opacity-50 disabled:hover:bg-rose-500 text-white font-bold text-sm rounded-xl shadow-md transition-all duration-200 active:scale-95 cursor-pointer flex items-center justify-center gap-2"
          >
            <XCircle class="w-4 h-4" />
            İptal Et
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Yumuşak Modal & Sayfa Giriş Animasyonu */
.animate-slide-in {
  animation: slideIn 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
@keyframes slideIn {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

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