<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import orderService from '../../api/orderService';
import { 
  ChevronLeft, 
  Lock, 
  AlertTriangle, 
  XCircle, 
  Check, 
  Receipt, 
  Plus, 
  Clock,
  ListOrdered,
  ChefHat,
  BellRing,
  CheckCircle2,
  AlertCircle
} from 'lucide-vue-next';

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

// Profesyonel Zaman Çizelgesi Adımları ve İkonları
const statusSteps = [
  { key: 'PENDING', label: 'Sipariş Alındı', desc: 'Siparişiniz mutfağa iletildi, onay bekliyor.', icon: Clock },
  { key: 'PREPARING', label: 'Hazırlanıyor', desc: 'Şeflerimiz yemeğinizi özenle hazırlıyor.', icon: ChefHat },
  { key: 'READY', label: 'Servis Bekliyor', desc: 'Siparişiniz hazırlandı, masanıza getiriliyor.', icon: BellRing },
  { key: 'DELIVERED', label: 'Servis Edildi', desc: 'Yemekleriniz masanıza ulaştı. Afiyet olsun!', icon: CheckCircle2 }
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
  return date.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' });
});

const formatEstimatedDeliveryTime = (createdAtStr, estimatedPrepTime) => {
  if (!createdAtStr || !estimatedPrepTime) return '';
  const date = new Date(createdAtStr);
  date.setMinutes(date.getMinutes() + estimatedPrepTime);
  return date.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' });
};

const getItemTotalPrice = (item) => {
  let price = Number(item.unitPrice || 0);
  if (item.orderItemOptions) {
    item.orderItemOptions.forEach(opt => {
      price += Number(opt.additionalPrice || 0);
    });
  }
  return price * item.quantity;
};

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

const goBackToOrders = () => {
  router.push(`/menu/${tenantId}/orders`);
};

const goBackToMenu = () => {
  router.push(`/menu/${tenantId}/catalog`);
};
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-slate-50 font-sans text-slate-900 pb-32 relative shadow-2xl overflow-hidden flex flex-col justify-between">
    
    <!-- Dekoratif Arka Plan (Soft Premium Blur) -->
    <div class="absolute -top-32 -right-32 w-80 h-80 bg-slate-200/50 rounded-full blur-3xl pointer-events-none"></div>
    <div class="absolute -bottom-32 -left-32 w-80 h-80 bg-slate-300/30 rounded-full blur-3xl pointer-events-none"></div>

    <div class="z-10 flex-1 flex flex-col">
      <!-- Header -->
      <header class="sticky top-0 z-40 bg-white/90 backdrop-blur-md px-5 py-4 flex justify-between items-center border-b border-slate-100 shadow-sm animate-fade-in">
        <button @click="goBackToOrders" class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-100 hover:bg-slate-200 transition-colors text-slate-700 active:scale-95">
          <ChevronLeft class="w-5 h-5" />
        </button>
        <div class="text-center">
          <h1 class="text-lg font-black tracking-tight text-slate-900">Canlı Takip</h1>
          <p class="text-[11px] text-slate-500 font-bold uppercase tracking-widest mt-0.5">Masa {{ tableNo }}</p>
        </div>
        <div class="w-10"></div>
      </header>

      <!-- 1. Yükleme Ekranı -->
      <div v-if="loading" class="flex-1 flex flex-col items-center justify-center py-32 text-slate-400">
        <div class="w-12 h-12 border-4 border-slate-200 border-t-slate-900 rounded-full animate-spin mb-4"></div>
        <p class="font-semibold text-sm">Sipariş durumu sorgulanıyor...</p>
      </div>

      <!-- 2. Oturum Kapandı Ekranı -->
      <div v-else-if="isSessionClosed" class="flex-1 flex flex-col items-center justify-center px-6 py-20 text-center animate-fade-in">
        <div class="w-20 h-20 bg-slate-100 text-slate-400 rounded-[2rem] flex items-center justify-center mx-auto mb-6 shadow-inner border border-slate-200">
          <Lock class="w-8 h-8" />
        </div>
        <h3 class="text-2xl font-black text-slate-900 tracking-tight mb-3">Oturum Sonlandırıldı</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-8 font-medium">
          Bu masanın oturumu kapatılmıştır. Siparişleriniz artık görüntülenemez. Lütfen masadaki QR kodu tekrar taratın.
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
        <button @click="fetchOrderDetails" class="w-full py-4 bg-slate-900 hover:bg-slate-800 text-white rounded-2xl font-bold shadow-lg shadow-slate-900/20 active:scale-95 transition-all">
          Tekrar Dene
        </button>
      </div>

      <div v-else class="px-5 mt-6 space-y-6 animate-fade-in">
        
        <!-- Üst Sipariş Bilgi Kartı -->
        <div class="bg-white rounded-3xl p-5 shadow-[0_2px_15px_rgba(0,0,0,0.03)] border border-slate-100 flex justify-between items-center">
          <div class="flex flex-col gap-1">
            <p class="text-[10px] text-slate-400 font-bold uppercase tracking-wider flex items-center gap-1.5">
              <Clock class="w-3.5 h-3.5" /> {{ formattedDate }}
            </p>
            <p class="text-sm font-black text-slate-800">ID: #{{ orderId.substring(0, 8).toUpperCase() }}</p>
          </div>
          <span 
            v-if="order.status === 'CANCELLED'" 
            class="px-3 py-1.5 bg-rose-50 text-rose-600 border border-rose-100 rounded-lg text-[10px] font-bold uppercase tracking-widest"
          >
            İptal Edildi
          </span>
          <span 
            v-else 
            class="px-3 py-1.5 bg-slate-900 text-white rounded-lg text-[10px] font-bold uppercase tracking-widest flex items-center gap-1.5 shadow-md shadow-slate-900/20"
          >
            <span class="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
            Canlı Takip
          </span>
        </div>

        <!-- Estimated Delivery Time Card (If PENDING or PREPARING and estimatedPreparationTime exists) -->
        <div v-if="(order.status === 'PENDING' || order.status === 'PREPARING') && order.estimatedPreparationTime" class="bg-gradient-to-r from-indigo-50 to-indigo-100/50 border border-indigo-100 rounded-3xl p-5 shadow-sm flex items-center gap-4 animate-fade-in">
          <div class="w-12 h-12 bg-white text-indigo-600 rounded-2xl flex items-center justify-center shadow-inner border border-indigo-100 shrink-0">
            <Clock class="w-6 h-6 animate-pulse" />
          </div>
          <div class="min-w-0">
            <div class="text-[10px] font-black text-indigo-500 uppercase tracking-widest mb-0.5">Tahmini Teslimat</div>
            <div class="text-xl font-black text-slate-900 leading-none mb-1">
              Saat {{ formatEstimatedDeliveryTime(order.createdAt, order.estimatedPreparationTime) }}
            </div>
            <div class="text-xs text-slate-500 font-semibold leading-relaxed">
              Siparişiniz yaklaşık <span class="text-indigo-700 font-bold">{{ order.estimatedPreparationTime }} dakika</span> içinde hazır olacaktır.
            </div>
          </div>
        </div>

        <!-- İptal Durumu Kartı (Eğer İptal Edildiyse) -->
        <div v-if="order.status === 'CANCELLED'" class="bg-rose-50 border border-rose-200 rounded-3xl p-6 text-center animate-slide-in">
          <div class="w-14 h-14 bg-white text-rose-500 rounded-2xl flex items-center justify-center mx-auto mb-4 shadow-sm border border-rose-100">
            <XCircle class="w-8 h-8" />
          </div>
          <h4 class="font-black text-rose-900 text-lg mb-1.5">Sipariş İptal Edildi</h4>
          <p class="text-sm text-rose-700 font-medium leading-relaxed">
            Üzgünüz, siparişiniz restoran yönetimi tarafından iptal edildi. Konu hakkında garsonlarımızdan destek alabilirsiniz.
          </p>
        </div>

        <!-- Progress Timeline (İptal Değilse) -->
        <div v-else class="bg-white rounded-3xl p-6 shadow-[0_2px_15px_rgba(0,0,0,0.03)] border border-slate-100">
          <h3 class="font-black text-base text-slate-900 mb-6">Sipariş Durumu</h3>
          
          <div class="relative pl-9 space-y-8">
            <!-- Timeline Çubuğu (Background) -->
            <div class="absolute left-[15px] top-3 bottom-3 w-[3px] bg-slate-100 rounded-full"></div>
            <!-- Timeline Çubuğu (Active Fill) -->
            <div class="absolute left-[15px] top-3 w-[3px] bg-slate-900 rounded-full transition-all duration-700 ease-out" 
                 :style="{ height: `${Math.max(0, currentStepIndex) * 33.3}%` }">
            </div>

            <!-- Adımlar -->
            <div 
              v-for="(step, index) in statusSteps" 
              :key="step.key"
              class="relative flex flex-col items-start min-h-[48px]"
            >
              <!-- Adım İkonu (Dot) -->
              <div 
                class="absolute -left-[37px] top-0 w-8 h-8 rounded-full flex items-center justify-center border-2 z-10 transition-all duration-500"
                :class="[
                  index < currentStepIndex 
                    ? 'bg-slate-900 border-slate-900 text-white' 
                    : index === currentStepIndex 
                      ? 'bg-white border-slate-900 text-slate-900 shadow-[0_0_0_4px_rgba(15,23,42,0.1)]'
                      : 'bg-white border-slate-200 text-slate-300'
                ]"
              >
                <!-- Tamamlanmış Adım -->
                <Check v-if="index < currentStepIndex" class="w-4 h-4" />
                <!-- Aktif Adım İkonu -->
                <component v-else-if="index === currentStepIndex" :is="step.icon" class="w-4 h-4" />
                <!-- Bekleyen Adım İkonu -->
                <component v-else :is="step.icon" class="w-4 h-4 opacity-50" />
              </div>

              <!-- Adım Bilgisi -->
              <div class="ml-2 w-full">
                <h4 
                  class="font-black text-[15px] transition-colors duration-300"
                  :class="index <= currentStepIndex ? 'text-slate-900' : 'text-slate-400'"
                >
                  {{ step.label }}
                </h4>
                <p 
                  class="text-xs font-medium mt-1 leading-relaxed transition-all duration-300"
                  :class="index === currentStepIndex ? 'text-slate-500 h-auto opacity-100' : 'h-0 opacity-0 overflow-hidden'"
                >
                  {{ step.desc }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- Sipariş Edilen Ürünler Özeti -->
        <div class="bg-white rounded-3xl p-6 shadow-[0_2px_15px_rgba(0,0,0,0.03)] border border-slate-100">
          <h3 class="font-black text-base text-slate-900 mb-5 flex items-center gap-2">
            <Receipt class="w-4 h-4 text-slate-500" /> Hesap Özeti
          </h3>
          
          <div class="divide-y divide-slate-100">
            <div 
              v-for="item in order.orderItems" 
              :key="item.id"
              class="py-4 flex justify-between items-start gap-4 first:pt-0"
            >
              <div class="flex-1 min-w-0">
                <div class="flex items-start gap-2.5">
                  <span class="text-[11px] font-black text-white bg-slate-800 px-2 py-0.5 rounded-md mt-0.5 shrink-0">
                    {{ item.quantity }}x
                  </span>
                  <h4 class="font-bold text-sm text-slate-800 leading-snug">{{ item.productName }}</h4>
                </div>
                <!-- Ekstra Seçenekler -->
                <div v-if="item.orderItemOptions && item.orderItemOptions.length > 0" class="text-[11px] font-medium text-slate-500 mt-1.5 space-y-0.5 pl-9">
                  <div v-for="opt in item.orderItemOptions" :key="opt.id">
                    • {{ opt.optionTitle }}: <span class="text-slate-700 font-bold">{{ opt.valueName }}</span>
                    <span v-if="opt.additionalPrice > 0" class="text-slate-400 font-semibold">(+{{ formatCurrency(opt.additionalPrice) }})</span>
                  </div>
                </div>
              </div>
              <span class="text-sm font-black text-slate-900 shrink-0 mt-0.5">{{ formatCurrency(getItemTotalPrice(item)) }}</span>
            </div>
          </div>

          <!-- Müşteri Notu -->
          <div v-if="order.orderNote" class="mt-5 pt-4 border-t border-slate-100">
            <h4 class="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1.5 flex items-center gap-1.5">
              <AlertCircle class="w-3.5 h-3.5" /> Müşteri Notu
            </h4>
            <p class="text-sm font-semibold text-slate-700 italic bg-slate-50 p-3 rounded-xl border border-slate-100">"{{ order.orderNote }}"</p>
          </div>

          <!-- Toplam Fiyat Alanı -->
          <div class="mt-5 pt-5 border-t border-slate-100 space-y-2">
            <div class="flex justify-between text-sm font-semibold text-slate-500">
              <span>Ara Toplam</span>
              <span>{{ formatCurrency(Number(order.totalAmount)) }}</span>
            </div>
            <div class="flex justify-between text-lg font-black text-slate-900 pt-3 border-t border-slate-100/60">
              <span>Toplam Tutar</span>
              <span>{{ formatCurrency(Number(order.totalAmount)) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Sabit Alt Butonlar -->
    <div class="fixed bottom-0 left-0 right-0 p-5 bg-gradient-to-t from-slate-50 via-slate-50 to-transparent z-40 max-w-md mx-auto space-y-3 pb-8">
      <button 
        @click="goBackToMenu" 
        class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold text-sm shadow-[0_10px_30px_rgba(15,23,42,0.2)] active:scale-[0.98] transition-all flex items-center justify-center gap-2 cursor-pointer"
      >
        <Plus class="w-5 h-5" />
        Menüye Dön & Ekstra Sipariş Ver
      </button>

      <button 
        @click="goBackToOrders" 
        class="w-full py-4 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-2xl font-bold text-sm shadow-sm active:scale-[0.98] transition-all flex items-center justify-center gap-2 cursor-pointer"
      >
        <ListOrdered class="w-5 h-5" />
        Tüm Sipariş Geçmişim
      </button>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}

.animate-slide-in {
  animation: slideIn 0.4s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>