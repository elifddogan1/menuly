<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import orderService from '../../api/orderService';

const route = useRoute();
const router = useRouter();

const tenantId = route.params.tenantId;
const orderId = route.params.orderId;

const order = ref(null);
const loading = ref(true);
const error = ref(null);
const tableNo = ref(localStorage.getItem('table_no') || '9');
const isSessionClosed = ref(false);

let pollInterval = null;

const statusSteps = [
  { key: 'PENDING', label: 'Sipariş Alındı', desc: 'Siparişiniz mutfağa iletildi, onay bekliyor.' },
  { key: 'PREPARING', label: 'Hazırlanıyor', desc: 'Şeflerimiz yemeğinizi özenle hazırlıyor.' },
  { key: 'READY', label: 'Hazır', desc: 'Siparişiniz hazırlandı, garsonumuz masanıza getiriyor.' },
  { key: 'DELIVERED', label: 'Servis Edildi', desc: 'Yemekleriniz masanıza ulaştı. Afiyet olsun!' }
];

const fetchOrderDetails = async () => {
  try {
    const response = await orderService.getPublicOrder(tenantId, orderId);
    order.value = response.data;
    error.value = null;
    isSessionClosed.value = false;
  } catch (err) {
    console.error('Sipariş detayı yüklenirken hata:', err);
    if (err.response && (err.response.status === 400 || err.response.status === 403)) {
      isSessionClosed.value = true;
    } else {
      if (loading.value) {
        error.value = 'Sipariş bilgileri alınamadı. İnternet bağlantınızı kontrol edin.';
      }
    }
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await fetchOrderDetails();
  
  // Her 10 saniyede bir sipariş durumunu güncelle
  pollInterval = setInterval(fetchOrderDetails, 10000);
});

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval);
  }
});

const currentStepIndex = computed(() => {
  if (!order.value) return -1;
  if (order.value.status === 'CANCELLED') return -2;
  return statusSteps.findIndex(step => step.key === order.value.status);
});

const formattedDate = computed(() => {
  if (!order.value || !order.value.createdAt) return '';
  const date = new Date(order.value.createdAt);
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
});

const getItemTotalPrice = (item) => {
  let price = Number(item.unitPrice || 0);
  if (item.orderItemOptions) {
    item.orderItemOptions.forEach(opt => {
      price += Number(opt.additionalPrice || 0);
    });
  }
  return price * item.quantity;
};

const goBackToOrders = () => {
  router.push(`/menu/${tenantId}/orders`);
};

const goBackToMenu = () => {
  router.push(`/menu/${tenantId}/catalog`);
};
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-[#F9FAFB] font-sans text-gray-900 pb-12 relative shadow-2xl overflow-hidden flex flex-col justify-between">
    <!-- Abstract background details -->
    <div class="absolute -top-40 -right-40 w-96 h-96 bg-red-800/5 rounded-full blur-3xl"></div>
    <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-red-950/10 rounded-full blur-3xl"></div>

    <div class="z-10 flex-1">
      <!-- Header -->
      <header class="sticky top-0 bg-white/80 backdrop-blur-md px-5 py-4 flex justify-between items-center rounded-b-3xl shadow-[0_4px_30px_rgba(0,0,0,0.02)]">
        <button @click="goBackToOrders" class="w-10 h-10 flex items-center justify-center rounded-full bg-gray-50 border border-gray-100 text-gray-700">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
        </button>
        <div class="text-center">
          <h1 class="text-lg font-bold">Sipariş Takibi</h1>
          <p class="text-xs text-[#991B1B] font-semibold">Masa {{ tableNo }}</p>
        </div>
        <div class="w-10"></div>
      </header>

      <!-- Loading State -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-32 text-gray-400">
        <div class="w-12 h-12 border-4 border-red-100 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
        <p class="font-medium animate-pulse">Sipariş bilgileri yükleniyor...</p>
      </div>

      <!-- Session Closed State -->
      <div v-else-if="isSessionClosed" class="px-6 py-20 text-center">
        <div class="w-20 h-20 bg-amber-50 text-amber-600 rounded-full flex items-center justify-center text-4xl mx-auto mb-6 border border-amber-100 shadow-sm">🔒</div>
        <h3 class="text-xl font-bold text-gray-900 mb-2">Oturum Sonlandırıldı</h3>
        <p class="text-gray-500 text-sm leading-relaxed mb-8">
          Bu masanın oturumu kapatılmıştır. Siparişleriniz artık görüntülenemez. Lütfen masadaki QR kodu tekrar taratın.
        </p>
        <button @click="router.push(`/menu/${tenantId}`)" class="w-full py-4 bg-[#991B1B] text-white rounded-full font-bold shadow-md shadow-red-900/20 active:scale-95 transition-transform">
          Ana Sayfaya Git
        </button>
      </div>

      <!-- Error State -->
      <div v-else-if="error" class="px-6 py-16 text-center">
        <div class="w-16 h-16 bg-red-50 text-red-600 rounded-full flex items-center justify-center text-3xl mx-auto mb-4">⚠️</div>
        <h3 class="text-xl font-bold text-gray-900 mb-2">Hata Oluştu</h3>
        <p class="text-gray-500 text-sm leading-relaxed mb-6">{{ error }}</p>
        <button @click="fetchOrderDetails" class="px-6 py-3 bg-[#991B1B] text-white rounded-full font-bold shadow-md shadow-red-900/20">
          Tekrar Dene
        </button>
      </div>

      <div v-else class="px-5 mt-6 space-y-6">
        <!-- Order Info Card -->
        <div class="bg-white rounded-3xl p-5 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-gray-50 flex justify-between items-center">
          <div>
            <p class="text-xs text-gray-400 font-medium">Sipariş Zamanı: {{ formattedDate }}</p>
            <p class="text-sm font-bold text-gray-800 mt-1">ID: #{{ orderId.substring(0, 8).toUpperCase() }}</p>
          </div>
          <span 
            v-if="order.status === 'CANCELLED'" 
            class="px-3 py-1 bg-red-50 text-red-600 rounded-full text-xs font-bold uppercase tracking-wider"
          >
            İptal Edildi
          </span>
          <span 
            v-else 
            class="px-3 py-1 bg-red-50 text-[#991B1B] rounded-full text-xs font-bold uppercase tracking-wider animate-pulse"
          >
            Canlı Takip
          </span>
        </div>

        <!-- Progress Timeline (If not Cancelled) -->
        <div v-if="order.status !== 'CANCELLED'" class="bg-white rounded-3xl p-6 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-gray-50">
          <h3 class="font-bold text-base text-gray-900 mb-6">Sipariş Durumu</h3>
          
          <div class="relative pl-8 space-y-8">
            <!-- Timeline Line -->
            <div class="absolute left-[11px] top-2 bottom-2 w-0.5 bg-gray-100">
              <div 
                class="w-full bg-[#991B1B] transition-all duration-500" 
                :style="{ height: `${Math.max(0, currentStepIndex) * 33.3}%` }"
              ></div>
            </div>

            <!-- Steps -->
            <div 
              v-for="(step, index) in statusSteps" 
              :key="step.key"
              class="relative flex flex-col items-start"
            >
              <!-- Step Indicator Dot -->
              <div 
                class="absolute -left-[27px] top-1.5 w-6 h-6 rounded-full flex items-center justify-center border-2 z-10 transition-all duration-300"
                :class="[
                  index <= currentStepIndex 
                    ? 'bg-[#991B1B] border-[#991B1B] text-white shadow-md shadow-red-900/20' 
                    : 'bg-white border-gray-200 text-gray-300',
                  index === currentStepIndex ? 'ring-4 ring-red-100 animate-pulse' : ''
                ]"
              >
                <!-- Checked/Active/Pending Icons -->
                <svg v-if="index < currentStepIndex" class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
                </svg>
                <div v-else-if="index === currentStepIndex" class="w-2 h-2 bg-white rounded-full"></div>
                <div v-else class="w-1.5 h-1.5 bg-gray-200 rounded-full"></div>
              </div>

              <!-- Step Info -->
              <div class="ml-2">
                <h4 
                  class="font-bold text-sm transition-colors duration-300"
                  :class="index <= currentStepIndex ? 'text-gray-900' : 'text-gray-400'"
                >
                  {{ step.label }}
                </h4>
                <p 
                  v-if="index <= currentStepIndex" 
                  class="text-xs text-gray-500 mt-1 leading-relaxed"
                >
                  {{ step.desc }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- Cancelled State Card -->
        <div v-else class="bg-red-50/50 border border-red-100 rounded-3xl p-6 text-center">
          <div class="w-12 h-12 bg-red-100 text-red-600 rounded-full flex items-center justify-center text-xl mx-auto mb-3">✕</div>
          <h4 class="font-bold text-red-950">Sipariş İptal Edildi</h4>
          <p class="text-xs text-red-800/80 mt-1 leading-relaxed">Üzgünüz, siparişiniz restoran yönetimi tarafından iptal edildi. Konu hakkında garsonlarımıza danışabilirsiniz.</p>
        </div>

        <!-- Ordered Items Summary -->
        <div class="bg-white rounded-3xl p-6 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-gray-50">
          <h3 class="font-bold text-base text-gray-900 mb-4">Sipariş Detayı</h3>
          
          <div class="divide-y divide-gray-100">
            <div 
              v-for="item in order.orderItems" 
              :key="item.id"
              class="py-3 flex justify-between items-start gap-4"
            >
              <div class="flex-1">
                <div class="flex items-center gap-2">
                  <span class="text-xs font-bold px-2 py-0.5 bg-red-50 text-[#991B1B] rounded-md">x{{ item.quantity }}</span>
                  <h4 class="font-bold text-sm text-gray-800">{{ item.productName }}</h4>
                </div>
                <!-- Selected Options -->
                <div v-if="item.orderItemOptions && item.orderItemOptions.length > 0" class="text-[11px] text-gray-400 mt-1 space-y-0.5">
                  <div v-for="opt in item.orderItemOptions" :key="opt.id">
                    • {{ opt.optionTitle }}: {{ opt.valueName }} <span v-if="opt.additionalPrice > 0">(+₺{{ opt.additionalPrice }})</span>
                  </div>
                </div>
              </div>
              <span class="text-sm font-bold text-gray-700">₺{{ getItemTotalPrice(item).toFixed(2) }}</span>
            </div>
          </div>

          <!-- Note Section if exists -->
          <div v-if="order.orderNote" class="mt-4 pt-4 border-t border-gray-100">
            <h4 class="text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Sipariş Notunuz:</h4>
            <p class="text-xs italic text-gray-600">"{{ order.orderNote }}"</p>
          </div>

          <!-- Total Bill Details -->
          <div class="mt-4 pt-4 border-t border-gray-100 space-y-2">
            <div class="flex justify-between text-xs text-gray-400">
              <span>Ara Toplam</span>
              <span>₺{{ Number(order.totalAmount).toFixed(2) }}</span>
            </div>
            <div class="flex justify-between text-base font-black text-gray-900 pt-2 border-t border-gray-100/50">
              <span>Toplam Tutar</span>
              <span class="text-[#991B1B]">₺{{ Number(order.totalAmount).toFixed(2) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Actions -->
    <div class="px-5 mt-8 z-10 space-y-3">
      <button 
        @click="goBackToOrders" 
        class="w-full py-4 bg-[#991B1B] text-white rounded-full font-bold text-base shadow-md shadow-red-900/20 active:scale-[0.99] transition-all flex items-center justify-center gap-2"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01" />
        </svg>
        Tüm Siparişlerimi Gör
      </button>

      <button 
        @click="goBackToMenu" 
        class="w-full py-4 bg-white border border-gray-200 hover:border-[#991B1B] text-gray-700 hover:text-[#991B1B] rounded-full font-bold text-base shadow-sm active:scale-[0.99] transition-all flex items-center justify-center gap-2"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
        </svg>
        Menüye Dön & Ekstra Ekle
      </button>
    </div>
  </div>
</template>

<style scoped>
/* Real-time pulse ring animation for active step */
.ring-4 {
  box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.15);
}
</style>
