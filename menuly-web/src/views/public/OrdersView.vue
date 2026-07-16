<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import orderService from '../../api/orderService';

const route = useRoute();
const router = useRouter();

const tenantId = route.params.tenantId;
const activeSessionId = localStorage.getItem('active_session_id');
const tableNo = ref(localStorage.getItem('table_no') || '9');

const orders = ref([]);
const loading = ref(true);
const error = ref(null);
const isSessionClosed = ref(false);

let pollInterval = null;

const statusBadgeClasses = (status) => {
  switch (status) {
    case 'PENDING':
      return 'bg-amber-50 text-amber-700 border border-amber-100';
    case 'PREPARING':
      return 'bg-blue-50 text-blue-700 border border-blue-100 animate-pulse';
    case 'READY':
      return 'bg-green-50 text-green-700 border border-green-100 font-bold';
    case 'DELIVERED':
      return 'bg-gray-100 text-gray-700 border border-gray-200';
    case 'CANCELLED':
      return 'bg-red-50 text-red-700 border border-red-100';
    default:
      return 'bg-gray-50 text-gray-500 border border-gray-150';
  }
};

const statusLabels = {
  PENDING: 'Onay Bekliyor',
  PREPARING: 'Hazırlanıyor',
  READY: 'Hazır / Yolda',
  DELIVERED: 'Teslim Edildi',
  CANCELLED: 'İptal Edildi'
};

const fetchOrders = async () => {
  if (!activeSessionId) {
    error.value = 'Aktif masa oturumu bulunamadı. Lütfen QR kodu tekrar taratın.';
    loading.value = false;
    return;
  }

  try {
    const response = await orderService.getPublicOrdersBySession(tenantId, activeSessionId);
    orders.value = response.data;
    error.value = null;
    isSessionClosed.value = false;
  } catch (err) {
    console.error('Siparişler yüklenirken hata oluştu:', err);
    // If the server says session is closed or order access is forbidden (400/403/500)
    // We can assume session status check failed
    if (err.response && (err.response.status === 400 || err.response.status === 403)) {
      isSessionClosed.value = true;
    } else {
      if (loading.value) {
        error.value = 'Siparişleriniz yüklenemedi. Lütfen internet bağlantınızı kontrol edin.';
      }
    }
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await fetchOrders();
  // Her 10 saniyede bir sipariş durumlarını güncelle
  pollInterval = setInterval(fetchOrders, 10000);
});

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval);
  }
});

const formatTime = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
};

const goBackToMenu = () => {
  router.push(`/menu/${tenantId}/catalog`);
};

const goToOrderDetail = (orderId) => {
  router.push(`/menu/${tenantId}/orders/${orderId}`);
};

const totalSessionAmount = computed(() => {
  return orders.value
    .filter(o => o.status !== 'CANCELLED')
    .reduce((sum, o) => sum + Number(o.totalAmount || 0), 0);
});
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-[#F9FAFB] font-sans text-gray-900 pb-24 relative shadow-2xl overflow-hidden flex flex-col justify-between">
    <!-- Background decorations -->
    <div class="absolute -top-40 -right-40 w-96 h-96 bg-red-800/5 rounded-full blur-3xl"></div>
    <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-red-950/10 rounded-full blur-3xl"></div>

    <div class="z-10 flex-1">
      <!-- Header -->
      <header class="sticky top-0 bg-white/80 backdrop-blur-md px-5 py-4 flex justify-between items-center rounded-b-3xl shadow-[0_4px_30px_rgba(0,0,0,0.02)]">
        <button @click="goBackToMenu" class="w-10 h-10 flex items-center justify-center rounded-full bg-gray-50 border border-gray-100 text-gray-700">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
        </button>
        <div class="text-center">
          <h1 class="text-lg font-bold">Siparişlerim</h1>
          <p class="text-xs text-[#991B1B] font-semibold">Masa {{ tableNo }}</p>
        </div>
        <div class="w-10"></div>
      </header>

      <!-- Loading State -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-32 text-gray-400">
        <div class="w-12 h-12 border-4 border-red-100 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
        <p class="font-medium animate-pulse">Siparişleriniz yükleniyor...</p>
      </div>

      <!-- Session Closed State -->
      <div v-else-if="isSessionClosed" class="px-6 py-20 text-center">
        <div class="w-20 h-20 bg-amber-50 text-amber-600 rounded-full flex items-center justify-center text-4xl mx-auto mb-6 shadow-sm border border-amber-100">🔒</div>
        <h3 class="text-xl font-bold text-gray-900 mb-2">Oturum Sonlandırıldı</h3>
        <p class="text-gray-500 text-sm leading-relaxed mb-8">
          Bu masanın oturumu kapatılmıştır. Yeni bir sipariş vermek veya önceki siparişlerinizi görüntülemek için lütfen masadaki QR kodu tekrar taratın.
        </p>
        <button @click="router.push(`/menu/${tenantId}`)" class="w-full py-4 bg-[#991B1B] text-white rounded-full font-bold shadow-md shadow-red-900/20 active:scale-95 transition-transform">
          Ana Sayfaya Git
        </button>
      </div>

      <!-- Error State -->
      <div v-else-if="error" class="px-6 py-20 text-center">
        <div class="w-16 h-16 bg-red-50 text-red-600 rounded-full flex items-center justify-center text-3xl mx-auto mb-4 border border-red-100">⚠️</div>
        <h3 class="text-xl font-bold text-gray-900 mb-2">Hata Oluştu</h3>
        <p class="text-gray-500 text-sm leading-relaxed mb-6">{{ error }}</p>
        <button @click="fetchOrders" class="px-6 py-3 bg-[#991B1B] text-white rounded-full font-bold shadow-md shadow-red-900/20 active:scale-95 transition-transform">
          Tekrar Dene
        </button>
      </div>

      <!-- Empty State -->
      <div v-else-if="orders.length === 0" class="px-6 py-24 text-center">
        <div class="w-20 h-20 bg-gray-50 text-gray-300 rounded-full flex items-center justify-center text-4xl mx-auto mb-6 border border-gray-100">📋</div>
        <h3 class="text-lg font-bold text-gray-900 mb-1">Henüz Sipariş Yok</h3>
        <p class="text-gray-400 text-sm leading-relaxed mb-8">Bu masa oturumunda henüz verilmiş bir siparişiniz bulunmamaktadır.</p>
        <button @click="goBackToMenu" class="px-8 py-4 bg-[#991B1B] text-white rounded-full font-bold shadow-lg shadow-red-800/20 active:scale-95 transition-transform">
          Hemen Sipariş Ver
        </button>
      </div>

      <!-- Content State -->
      <div v-else class="px-5 mt-6 space-y-4">
        
        <!-- Session Total Card -->
        <div class="bg-gradient-to-br from-[#991B1B] to-[#7F1D1D] rounded-3xl p-5 text-white shadow-xl shadow-red-950/20">
          <div class="flex justify-between items-center">
            <div>
              <p class="text-xs text-red-200/90 font-medium">Toplam Oturum Harcaması</p>
              <h3 class="text-2xl font-black mt-1">₺{{ totalSessionAmount.toFixed(2) }}</h3>
            </div>
            <div class="px-3.5 py-1.5 bg-white/10 backdrop-blur-md rounded-full text-xs font-bold uppercase tracking-wider">
              Aktif Oturum
            </div>
          </div>
        </div>

        <h3 class="font-bold text-base text-gray-900 pt-2 px-1">Tüm Siparişleriniz</h3>

        <!-- Orders List -->
        <div class="space-y-4">
          <div 
            v-for="order in orders" 
            :key="order.id"
            @click="goToOrderDetail(order.id)"
            class="bg-white rounded-3xl p-5 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-gray-50 cursor-pointer active:scale-[0.99] transition-transform hover:border-red-100"
          >
            <!-- Order Header -->
            <div class="flex justify-between items-start mb-4">
              <div>
                <p class="text-xs text-gray-400 font-medium">Saat: {{ formatTime(order.createdAt) }}</p>
                <h4 class="text-sm font-bold text-gray-800 mt-0.5">ID: #{{ order.id.substring(0, 8).toUpperCase() }}</h4>
              </div>
              <span 
                class="px-2.5 py-1 rounded-full text-xs font-semibold tracking-wide"
                :class="statusBadgeClasses(order.status)"
              >
                {{ statusLabels[order.status] }}
              </span>
            </div>

            <!-- Order Items Preview -->
            <div class="space-y-1.5 border-t border-gray-50 pt-3">
              <div 
                v-for="item in order.orderItems" 
                :key="item.id"
                class="flex items-center justify-between text-xs text-gray-600"
              >
                <div class="flex items-center gap-1.5">
                  <span class="font-bold text-[#991B1B]">x{{ item.quantity }}</span>
                  <span class="font-medium truncate max-w-[200px]">{{ item.productName }}</span>
                </div>
                <span class="text-gray-400">₺{{ (Number(item.unitPrice) * item.quantity).toFixed(2) }}</span>
              </div>
            </div>

            <!-- Order Footer -->
            <div class="flex justify-between items-center border-t border-gray-50 mt-4 pt-3 text-sm">
              <span class="text-gray-500 font-medium">Sipariş Tutarı:</span>
              <span class="text-[#991B1B] font-black">₺{{ Number(order.totalAmount).toFixed(2) }}</span>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- Bottom Actions -->
    <div v-if="orders.length > 0" class="px-5 mt-6 z-10">
      <button 
        @click="goBackToMenu" 
        class="w-full py-4 bg-white border border-gray-200 hover:border-[#991B1B] text-gray-700 hover:text-[#991B1B] rounded-full font-bold text-base shadow-sm transition-all duration-200 flex items-center justify-center gap-2"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
        </svg>
        Menüye Dön ve Sipariş Ekle
      </button>
    </div>
  </div>
</template>

<style scoped>
</style>
