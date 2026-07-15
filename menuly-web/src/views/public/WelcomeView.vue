<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useTableSession } from '../../composables/useTableSession';
import tenantService from '../../api/tenantService';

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
    error.value = 'Geçersiz QR kod veya eksik parametreler.';
    loading.value = false;
    return;
  }

  try {
    const response = await tenantService.getTableByHash(tenantId, qrHash);
    tableInfo.value = response.data;
  } catch (err) {
    console.error('Masa bilgisi alınamadı:', err);
    error.value = 'Masa bilgisi doğrulanamadı. Lütfen QR kodu tekrar taratın.';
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
    alert('Oturum başlatılamadı, lütfen tekrar deneyin.');
  } finally {
    startingSession.value = false;
  }
};
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-[#F9FAFB] font-sans text-gray-900 relative shadow-2xl overflow-hidden flex flex-col justify-between p-6">
    <!-- Abstract background details -->
    <div class="absolute -top-40 -right-40 w-96 h-96 bg-red-800/5 rounded-full blur-3xl"></div>
    <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-red-950/10 rounded-full blur-3xl"></div>

    <div class="flex-1 flex flex-col justify-center items-center z-10 py-10">
      <div v-if="loading" class="flex flex-col items-center justify-center py-10">
        <div class="w-12 h-12 border-4 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-6"></div>
        <p class="text-slate-500 font-medium animate-pulse">Masa bilgileri doğrulanıyor...</p>
      </div>

      <div v-else-if="error" class="flex flex-col items-center justify-center py-6 w-full text-center">
        <div class="w-16 h-16 bg-red-50 text-[#991B1B] rounded-full flex items-center justify-center text-3xl mb-4 shadow-sm">⚠️</div>
        <h3 class="text-xl font-bold text-slate-900 mb-2">Hata Oluştu</h3>
        <p class="text-slate-500 text-sm leading-relaxed mb-6">{{ error }}</p>
        <button 
          @click="window.location.reload()" 
          class="px-5 py-2.5 bg-red-50 text-[#991B1B] hover:bg-red-100 rounded-xl text-sm font-semibold transition"
        >
          Tekrar Dene
        </button>
      </div>

      <div v-else class="flex flex-col items-center w-full text-center">
        <!-- Logo Area -->
        <div class="mb-10">
          <div 
            v-motion
            :initial="{ scale: 0.8, rotate: -10 }"
            :enter="{ scale: 1, rotate: 0, transition: { delay: 200, type: 'spring', stiffness: 200 } }"
            class="w-20 h-20 bg-gradient-to-tr from-[#991B1B] to-[#7F1D1D] rounded-2xl inline-flex items-center justify-center text-white text-4xl font-extrabold shadow-lg shadow-red-900/20 mb-4"
          >
            M
          </div>
          <h1 class="text-3xl font-extrabold tracking-tight text-gray-900">Menuly</h1>
          <p class="text-gray-400 text-sm mt-1.5 font-medium">Dijital QR Sipariş Sistemi</p>
        </div>

        <!-- Table Badge Area -->
        <div 
          v-motion
          :initial="{ opacity: 0, scale: 0.95 }"
          :enter="{ opacity: 1, scale: 1, transition: { delay: 400 } }"
          class="w-full mb-10 bg-white border border-gray-100/80 rounded-2xl p-6 shadow-sm"
        >
          <div class="text-2xl font-black text-[#991B1B] tracking-wider mb-2">MASA {{ tableInfo.tableNo }}</div>
          <p class="text-gray-500 text-sm leading-relaxed font-medium">Dijital menümüzü incelemek ve kolayca sipariş vermek için hazırsınız.</p>
        </div>

        <!-- Button -->
        <button 
          @click="handleEnterMenu" 
          :disabled="startingSession"
          v-motion
          :hovered="{ scale: 1.02 }"
          :tapped="{ scale: 0.98 }"
          class="w-full flex items-center justify-center py-4 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-bold text-base rounded-full shadow-lg shadow-red-900/30 transition-all duration-200 cursor-pointer"
        >
          <span v-if="startingSession" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin mr-2"></span>
          {{ startingSession ? 'Bağlanıyor...' : 'Menüyü Gör' }}
        </button>
      </div>
    </div>
    
    <!-- Footer / Branding inside the mobile frame -->
    <div class="text-center py-2 text-xs text-gray-300 z-10 font-medium">
      Powered by Menuly
    </div>
  </div>
</template>
