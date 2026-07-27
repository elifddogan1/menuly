<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import orderService from '../../api/orderService';
import { 
  ChevronLeft, 
  Lock, 
  AlertTriangle, 
  Receipt, 
  Plus, 
  Clock,
  RefreshCw,
  ShoppingBag
} from 'lucide-vue-next';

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

// Profesyonel Renk Kodları (Diğer Ekranlarla Senkronize)
const statusBadgeClasses = (status) => {
  switch (status) {
    case 'PENDING':
      return 'bg-amber-100/80 text-amber-700 border-amber-200/50';
    case 'PREPARING':
      return 'bg-indigo-100/80 text-indigo-700 border-indigo-200/50';
    case 'READY':
      return 'bg-emerald-50 text-emerald-700 border-emerald-200/50';
    case 'DELIVERED':
      return 'bg-slate-100 text-slate-500 border-slate-200';
    case 'CANCELLED':
      return 'bg-rose-100 text-rose-700 border-rose-200';
    default:
      return 'bg-slate-50 text-slate-500 border-slate-200';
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
  return date.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' });
};

const formatEstimatedDeliveryTime = (createdAtStr, estimatedPrepTime) => {
  if (!createdAtStr || !estimatedPrepTime) return '';
  const date = new Date(createdAtStr);
  date.setMinutes(date.getMinutes() + estimatedPrepTime);
  return date.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' });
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

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-slate-50 font-sans text-slate-900 pb-28 relative shadow-2xl overflow-hidden flex flex-col justify-between">
    
    <!-- Dekoratif Arka Plan (Soft Premium Blur) -->
    <div class="absolute -top-32 -right-32 w-80 h-80 bg-slate-200/50 rounded-full blur-3xl pointer-events-none"></div>
    <div class="absolute -bottom-32 -left-32 w-80 h-80 bg-slate-300/30 rounded-full blur-3xl pointer-events-none"></div>

    <div class="z-10 flex-1 flex flex-col">
      <!-- Header -->
      <header class="sticky top-0 z-40 bg-white/90 backdrop-blur-md px-5 py-4 flex justify-between items-center border-b border-slate-100 shadow-sm animate-fade-in">
        <button @click="goBackToMenu" class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-100 hover:bg-slate-200 transition-colors text-slate-700 active:scale-95">
          <ChevronLeft class="w-5 h-5" />
        </button>
        <div class="text-center">
          <h1 class="text-lg font-black tracking-tight text-slate-900">Siparişlerim</h1>
          <p class="text-[11px] text-slate-500 font-bold uppercase tracking-widest mt-0.5">Masa {{ tableNo }}</p>
        </div>
        <div class="w-10"></div>
      </header>

      <!-- 1. Yükleme Ekranı -->
      <div v-if="loading" class="flex-1 flex flex-col items-center justify-center py-32 text-slate-400">
        <div class="w-12 h-12 border-4 border-slate-200 border-t-slate-900 rounded-full animate-spin mb-4"></div>
        <p class="font-semibold text-sm">Siparişleriniz senkronize ediliyor...</p>
      </div>

      <!-- 2. Oturum Kapandı Ekranı -->
      <div v-else-if="isSessionClosed" class="flex-1 flex flex-col items-center justify-center px-6 py-20 text-center animate-fade-in">
        <div class="w-20 h-20 bg-slate-100 text-slate-400 rounded-[2rem] flex items-center justify-center mx-auto mb-6 shadow-inner border border-slate-200">
          <Lock class="w-8 h-8" />
        </div>
        <h3 class="text-2xl font-black text-slate-900 tracking-tight mb-3">Hesap Kapatıldı</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-8 font-medium">
          Bu masanın oturumu başarıyla sonlandırılmıştır. Yeni bir sipariş vermek için lütfen masadaki QR kodu tekrar taratın.
        </p>
        <button @click="router.push(`/menu/${tenantId}`)" class="w-full py-4 bg-slate-900 hover:bg-slate-800 text-white rounded-2xl font-bold shadow-lg shadow-slate-900/20 active:scale-95 transition-all">
          Ana Ekrana Dön
        </button>
      </div>

      <!-- 3. Hata Ekranı -->
      <div v-else-if="error" class="flex-1 flex flex-col items-center justify-center px-6 py-20 text-center animate-fade-in">
        <div class="w-20 h-20 bg-rose-50 text-rose-500 border border-rose-100 rounded-[2rem] flex items-center justify-center mx-auto mb-6 shadow-sm">
          <AlertTriangle class="w-10 h-10" />
        </div>
        <h3 class="text-2xl font-black text-slate-900 tracking-tight mb-3">Bağlantı Hatası</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-8 font-medium">{{ error }}</p>
        <button @click="fetchOrders" class="w-full py-4 bg-slate-900 hover:bg-slate-800 text-white rounded-2xl font-bold shadow-lg shadow-slate-900/20 active:scale-95 transition-all flex justify-center items-center gap-2">
          <RefreshCw class="w-5 h-5" />
          Tekrar Dene
        </button>
      </div>

      <!-- 4. Boş Durum (Sipariş Yok) -->
      <div v-else-if="orders.length === 0" class="flex-1 flex flex-col items-center justify-center px-6 py-24 text-center animate-fade-in">
        <div class="w-24 h-24 bg-white border border-slate-200 text-slate-300 rounded-full flex items-center justify-center mx-auto mb-6 shadow-sm">
          <ShoppingBag class="w-10 h-10" />
        </div>
        <h3 class="text-xl font-black text-slate-900 tracking-tight mb-2">Henüz Sipariş Yok</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-8 font-medium max-w-[260px]">
          Bu masa oturumunda henüz verilmiş bir siparişiniz bulunmamaktadır.
        </p>
        <button @click="goBackToMenu" class="px-8 py-4 bg-slate-900 text-white rounded-2xl font-bold shadow-lg shadow-slate-900/20 active:scale-95 transition-all flex items-center gap-2">
          <Plus class="w-5 h-5" />
          Hemen Sipariş Ver
        </button>
      </div>

      <!-- 5. İçerik Durumu (Siparişler Var) -->
      <div v-else class="px-5 mt-6 space-y-6 animate-fade-in pb-6">
        
        <!-- Toplam Harcama Kartı (Premium Gradient) -->
        <div class="bg-slate-900 rounded-3xl p-6 text-white shadow-xl shadow-slate-900/20 relative overflow-hidden">
          <div class="absolute -right-6 -top-6 w-32 h-32 bg-white/10 rounded-full blur-2xl"></div>
          <div class="flex justify-between items-center relative z-10">
            <div>
              <p class="text-[10px] text-slate-400 font-bold uppercase tracking-widest mb-1">Oturum Harcaması</p>
              <h3 class="text-3xl font-black tracking-tight">{{ formatCurrency(totalSessionAmount) }}</h3>
            </div>
            <div class="px-3.5 py-1.5 bg-white/10 border border-white/10 rounded-xl text-[10px] font-bold uppercase tracking-wider flex items-center gap-1.5">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
              Aktif
            </div>
          </div>
        </div>

        <h3 class="font-black text-base text-slate-900 pt-2 px-1 flex items-center gap-2">
          <Receipt class="w-4 h-4 text-slate-500" /> Sipariş Geçmişi
        </h3>

        <!-- Sipariş Kartları Listesi -->
        <div class="space-y-4">
          <div 
            v-for="order in orders" 
            :key="order.id"
            @click="goToOrderDetail(order.id)"
            class="bg-white rounded-3xl p-5 sm:p-6 shadow-[0_2px_15px_rgba(0,0,0,0.03)] border border-slate-100 cursor-pointer active:scale-[0.98] transition-all hover:shadow-md group relative overflow-hidden"
          >
            <!-- Card Header -->
            <div class="flex justify-between items-start mb-5">
              <div class="flex flex-col gap-1">
                <span class="text-[10px] text-slate-400 font-bold uppercase tracking-wider flex items-center gap-1.5">
                  <Clock class="w-3 h-3" /> {{ formatTime(order.createdAt) }}
                </span>
                <h4 class="text-sm font-black text-slate-800">ID: #{{ order.id.substring(0, 8).toUpperCase() }}</h4>
              </div>
              <span 
                class="px-2.5 py-1 rounded-lg text-[10px] font-bold uppercase tracking-wider border shrink-0"
                :class="statusBadgeClasses(order.status)"
              >
                {{ statusLabels[order.status] }}
              </span>
            </div>

            <!-- Estimated Delivery Time (If PENDING or PREPARING and estimatedPreparationTime exists) -->
            <div v-if="(order.status === 'PENDING' || order.status === 'PREPARING') && order.estimatedPreparationTime" class="mb-4 bg-indigo-50/70 border border-indigo-100/50 rounded-2xl p-3.5 flex items-center gap-3">
              <Clock class="w-4.5 h-4.5 text-indigo-600 shrink-0 animate-pulse" />
              <div class="text-xs">
                <span class="font-semibold text-slate-600">Tahmini Hazır Olma Saati:</span>
                <span class="font-black text-indigo-700 ml-1">{{ formatEstimatedDeliveryTime(order.createdAt, order.estimatedPreparationTime) }}</span>
                <span class="text-[10px] text-indigo-500 font-medium block">({{ order.estimatedPreparationTime }} dk. hazırlık süresi)</span>
              </div>
            </div>

            <!-- Sipariş Kalemleri -->
            <div class="space-y-3 border-t border-slate-100 pt-4">
              <div 
                v-for="item in order.orderItems" 
                :key="item.id"
                class="flex items-start justify-between gap-3 text-sm"
              >
                <div class="flex items-start gap-2.5 min-w-0">
                  <span class="text-[11px] font-black text-white bg-slate-800 px-2 py-0.5 rounded-md shrink-0 shadow-sm mt-0.5">
                    {{ item.quantity }}x
                  </span>
                  <span class="font-bold text-slate-700 line-clamp-2 leading-snug">{{ item.productName }}</span>
                </div>
                <span class="font-black text-slate-900 shrink-0 mt-0.5">{{ formatCurrency(Number(item.unitPrice) * item.quantity) }}</span>
              </div>
            </div>

            <!-- Card Footer -->
            <div class="flex justify-between items-center border-t border-slate-100 mt-5 pt-4">
              <span class="text-[11px] font-bold text-slate-500 uppercase tracking-wider">Sipariş Tutarı</span>
              <span class="text-lg font-black text-slate-900 tracking-tight">{{ formatCurrency(Number(order.totalAmount)) }}</span>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- Hızlı Sipariş Ekle Butonu (Sticky Bottom) -->
    <div v-if="orders.length > 0 && !isSessionClosed && !error" class="fixed bottom-6 left-0 right-0 px-5 max-w-md mx-auto z-40">
      <button 
        @click="goBackToMenu" 
        class="w-full py-4 sm:py-5 bg-white border-2 border-slate-900 text-slate-900 rounded-2xl font-black text-sm shadow-[0_10px_30px_rgba(15,23,42,0.15)] transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer active:scale-95"
      >
        <Plus class="w-5 h-5" />
        Menüye Dön & Sipariş Ekle
      </button>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>