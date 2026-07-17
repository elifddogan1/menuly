<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useTableSession } from '../../composables/useTableSession';
import tenantService from '../../api/tenantService';
import { 
  ScanLine, 
  MapPin, 
  ArrowRight, 
  AlertTriangle, 
  RefreshCw,
  Utensils
} from 'lucide-vue-next';

const route = useRoute();
const router = useRouter();
const { startSession } = useTableSession();

const tenantId = route.params.tenantId;
const qrHash = route.query.table;

const tableInfo = ref(null);
const loading = ref(true);
const error = ref(null);
const startingSession = ref(false);

onMounted(async () => {
  if (!tenantId || !qrHash) {
    error.value = 'Geçersiz QR kod veya eksik parametreler. Lütfen doğru bir karekod okuttuğunuzdan emin olun.';
    loading.value = false;
    return;
  }

  try {
    const response = await tenantService.getTableByHash(tenantId, qrHash);
    tableInfo.value = response.data;
  } catch (err) {
    console.error('Masa bilgisi alınamadı:', err);
    error.value = 'Masa bilgisi doğrulanamadı. Lütfen masanızdaki QR kodu tekrar taratın.';
  } finally {
    loading.value = false;
  }
});

const handleEnterMenu = async () => {
  if (!tableInfo.value) return;
  startingSession.value = true;
  try {
    const sessionResponse = await tenantService.createTableSession(tenantId, tableInfo.value.id);
    const sessionDetail = sessionResponse.data;
    
    // Oturumu locale kaydet
    startSession(tenantId, qrHash);
    localStorage.setItem('active_session_id', sessionDetail.id);
    localStorage.setItem('table_no', tableInfo.value.tableNo);

    // Menüye yönlendir
    router.push(`/menu/${tenantId}/catalog`);
  } catch (err) {
    console.error('Oturum başlatılamadı:', err);
    alert('Oturum başlatılamadı, lütfen personelden destek isteyin veya tekrar deneyin.');
  } finally {
    startingSession.value = false;
  }
};
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-slate-50 font-sans text-slate-900 relative shadow-2xl overflow-hidden flex flex-col justify-between p-6">
    
    <!-- Dekoratif Arka Plan (Soft Premium Blur) -->
    <div class="absolute -top-32 -right-32 w-80 h-80 bg-slate-200/50 rounded-full blur-3xl pointer-events-none"></div>
    <div class="absolute -bottom-32 -left-32 w-80 h-80 bg-slate-300/30 rounded-full blur-3xl pointer-events-none"></div>

    <div class="flex-1 flex flex-col justify-center items-center z-10 py-10 w-full animate-fade-in">
      
      <!-- 1. Yükleme Ekranı -->
      <div v-if="loading" class="flex flex-col items-center justify-center py-10 text-center w-full">
        <div class="relative w-24 h-24 mb-8 flex items-center justify-center">
          <div class="absolute inset-0 border-4 border-slate-100 rounded-full"></div>
          <div class="absolute inset-0 border-4 border-slate-900 rounded-full border-t-transparent animate-spin"></div>
          <ScanLine class="w-8 h-8 text-slate-400 animate-pulse" />
        </div>
        <h2 class="text-xl font-black text-slate-900 tracking-tight">Masa Doğrulanıyor</h2>
        <p class="text-slate-500 font-medium text-sm mt-2">Lütfen kısa bir süre bekleyin...</p>
      </div>

      <!-- 2. Hata Ekranı -->
      <div v-else-if="error" class="flex flex-col items-center justify-center py-6 w-full text-center">
        <div class="w-20 h-20 bg-white border border-rose-100 text-rose-500 rounded-[2rem] flex items-center justify-center mb-6 shadow-sm shadow-rose-100/50">
          <AlertTriangle class="w-10 h-10" />
        </div>
        <h3 class="text-2xl font-black text-slate-900 tracking-tight mb-3">Bağlantı Hatası</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-8 max-w-[280px]">{{ error }}</p>
        
        <button 
          @click="window.location.reload()" 
          class="w-full px-6 py-4 bg-white border border-slate-200 hover:bg-slate-50 hover:border-slate-300 text-slate-700 rounded-2xl text-sm font-bold transition-all shadow-sm flex items-center justify-center gap-2 active:scale-95"
        >
          <RefreshCw class="w-4 h-4" />
          Tekrar Dene
        </button>
      </div>

      <!-- 3. Başarılı Ekran (Masa Bulundu) -->
      <div v-else class="flex flex-col items-center w-full text-center">
        
        <!-- Marka Logosu -->
        <div class="mb-12">
          <div class="w-24 h-24 bg-slate-900 mx-auto rounded-[2rem] flex items-center justify-center text-white text-5xl font-black shadow-xl shadow-slate-900/20 mb-6">
            M
          </div>
          <h1 class="text-3xl font-black tracking-tight text-slate-900">Menuly</h1>
          <p class="text-slate-500 text-sm mt-2 font-medium">Dijital QR Sipariş Sistemi</p>
        </div>

        <!-- Masa Bilgi Kartı -->
        <div class="w-full mb-10 bg-white border border-slate-200 rounded-3xl p-8 shadow-sm relative overflow-hidden group">
          <!-- Dekoratif Kart İçi Parıltı -->
          <div class="absolute -right-10 -top-10 w-32 h-32 bg-slate-50 rounded-full blur-2xl"></div>
          
          <div class="relative z-10 flex flex-col items-center">
            <div class="w-14 h-14 bg-slate-50 border border-slate-100 text-slate-700 rounded-2xl flex items-center justify-center mb-5">
              <MapPin class="w-6 h-6" />
            </div>
            
            <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Konum Doğrulandı</div>
            <div class="text-4xl font-black text-slate-900 tracking-tight mb-4">Masa {{ tableInfo.tableNo }}</div>
            
            <p class="text-slate-500 text-sm leading-relaxed font-medium px-2">
              Dijital menümüzü incelemek ve kolayca sipariş vermek için hazırsınız.
            </p>
          </div>
        </div>

        <!-- Yönlendirme Butonu -->
        <button 
          @click="handleEnterMenu" 
          :disabled="startingSession"
          class="w-full flex items-center justify-center py-4 sm:py-5 bg-slate-900 hover:bg-slate-800 disabled:opacity-70 disabled:hover:bg-slate-900 text-white font-bold text-base rounded-2xl shadow-lg shadow-slate-900/20 transition-all duration-300 cursor-pointer active:scale-95 group"
        >
          <template v-if="startingSession">
            <span class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin mr-3"></span>
            Bağlanıyor...
          </template>
          <template v-else>
            <Utensils class="w-5 h-5 mr-2" />
            Menüyü Görüntüle
            <ArrowRight class="w-5 h-5 ml-2 group-hover:translate-x-1 transition-transform" />
          </template>
        </button>
      </div>
    </div>
    
    <!-- Footer Logo / Branding -->
    <div class="text-center py-4 text-[11px] font-bold text-slate-400 z-10 tracking-widest uppercase flex justify-center items-center gap-1.5">
      Powered by <span class="text-slate-900">Menuly</span>
    </div>
  </div>
</template>

<style scoped>
/* Sayfa Yükleme / Giriş Animasyonu */
.animate-fade-in {
  animation: fadeIn 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px) scale(0.98); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}
</style>