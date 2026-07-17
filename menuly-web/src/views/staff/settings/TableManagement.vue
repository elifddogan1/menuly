<script setup>
import { ref, onMounted } from 'vue';
import tenantService from '../../../api/tenantService';
import apiClient from '../../../api/apiClient';
import { 
  Plus, 
  Trash2, 
  Download, 
  QrCode, 
  Users, 
  RefreshCw, 
  AlertCircle,
  CheckCircle,
  X
} from 'lucide-vue-next';

// State
const tables = ref([]);
const loading = ref(false);
const error = ref(null);
const successMessage = ref('');

// Add Table Modal State
const isAddModalOpen = ref(false);
const newTableNo = ref('');
const addLoading = ref(false);
const addError = ref(null);

// Delete Confirmation Modal State
const isDeleteModalOpen = ref(false);
const tableToDelete = ref(null);
const deleteLoading = ref(false);

// QR Code Blobs
const qrCodeUrls = ref({});
const loadingQrs = ref({});

// Load tables
const fetchTables = async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await tenantService.getTables();
    // Sort tables naturally (e.g. Masa 1, Masa 2, Masa 10)
    tables.value = res.data.sort((a, b) => a.tableNo.localeCompare(b.tableNo, undefined, { numeric: true }));
    
    // Load QR codes for all loaded tables
    tables.value.forEach(table => {
      loadQrCode(table.id);
    });
  } catch (err) {
    console.error('Masalar yüklenirken hata:', err);
    error.value = 'Masalar yüklenirken bir hata oluştu. Lütfen tekrar deneyin.';
  } finally {
    loading.value = false;
  }
};

// Load QR code image securely as a blob
const loadQrCode = async (tableId) => {
  loadingQrs.value[tableId] = true;
  try {
    const response = await apiClient.get(`/tenant/tables/${tableId}/qr`, { responseType: 'blob' });
    // Revoke old URL if it exists to prevent memory leak
    if (qrCodeUrls.value[tableId]) {
      URL.revokeObjectURL(qrCodeUrls.value[tableId]);
    }
    qrCodeUrls.value[tableId] = URL.createObjectURL(response.data);
  } catch (err) {
    console.error(`QR Code yükleme hatası (${tableId}):`, err);
  } finally {
    loadingQrs.value[tableId] = false;
  }
};

// Add Table
const handleAddTable = async () => {
  if (!newTableNo.value.trim()) {
    addError.value = 'Masa numarası boş bırakılamaz.';
    return;
  }

  addLoading.value = true;
  addError.value = null;

  try {
    const tableData = {
      tableNo: newTableNo.value.trim()
    };
    const response = await tenantService.createTable(tableData);
    const newTable = response.data;
    
    showSuccess(`Masa ${newTable.tableNo} başarıyla eklendi.`);
    
    // Listeye ekle, sırala ve QR kodunu yükle
    tables.value.push(newTable);
    tables.value.sort((a, b) => a.tableNo.localeCompare(b.tableNo, undefined, { numeric: true }));
    loadQrCode(newTable.id);

    // Kapat ve temizle
    isAddModalOpen.value = false;
    newTableNo.value = '';
  } catch (err) {
    console.error('Masa eklenirken hata:', err);
    addError.value = 'Masa eklenirken hata oluştu. Masa numarası zaten kullanımda olabilir.';
  } finally {
    addLoading.value = false;
  }
};

// Trigger Delete Confirmation
const confirmDelete = (table) => {
  tableToDelete.value = table;
  isDeleteModalOpen.value = true;
};

// Delete Table Action
const handleDeleteTable = async () => {
  if (!tableToDelete.value) return;
  deleteLoading.value = true;

  try {
    await tenantService.deleteTable(tableToDelete.value.id);
    
    showSuccess(`Masa ${tableToDelete.value.tableNo} silindi.`);
    
    // Revoke URL memory
    if (qrCodeUrls.value[tableToDelete.value.id]) {
      URL.revokeObjectURL(qrCodeUrls.value[tableToDelete.value.id]);
      delete qrCodeUrls.value[tableToDelete.value.id];
    }
    
    // Listeden çıkar
    tables.value = tables.value.filter(t => t.id !== tableToDelete.value.id);
    isDeleteModalOpen.value = false;
    tableToDelete.value = null;
  } catch (err) {
    console.error('Masa silinirken hata:', err);
    alert('Masa silinemedi. Masaya bağlı aktif bir oturum veya ödenmemiş siparişler olabilir.');
  } finally {
    deleteLoading.value = false;
  }
};

// Download QR Code image as a file
const downloadQrCode = (table) => {
  const blobUrl = qrCodeUrls.value[table.id];
  if (!blobUrl) {
    alert('QR kod yüklenemedi. Lütfen sayfayı yenileyip tekrar deneyin.');
    return;
  }
  
  const link = document.createElement('a');
  link.href = blobUrl;
  link.download = `Masa_${table.tableNo.replace(/\s+/g, '_')}_QR.png`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

// Success notification helper
const showSuccess = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = '';
  }, 4000);
};

onMounted(() => {
  fetchTables();
});
</script>

<template>
  <div class="space-y-6">
    <!-- Success Alert toast -->
    <transition name="toast">
      <div v-if="successMessage" class="fixed top-6 right-6 z-50 bg-emerald-600 text-white px-5 py-3.5 rounded-2xl shadow-xl flex items-center gap-3 font-semibold text-sm">
        <CheckCircle class="w-5 h-5" />
        <span>{{ successMessage }}</span>
      </div>
    </transition>

    <!-- Header Panel -->
    <div class="bg-white rounded-3xl border border-slate-200/80 p-6 flex flex-col sm:flex-row items-center justify-between gap-4 shadow-sm">
      <div>
        <h1 class="text-xl font-black text-slate-900 flex items-center gap-2">
          <QrCode class="w-6 h-6 text-[#991B1B]" />
          Masa Yönetimi
        </h1>
        <p class="text-xs text-slate-400 font-medium mt-1">Masaları yönetin, silin veya QR kodlarını indirin.</p>
      </div>

      <div class="flex items-center gap-2 w-full sm:w-auto">
        <button 
          @click="fetchTables"
          class="p-2.5 bg-slate-100 hover:bg-slate-200 rounded-xl text-slate-600 transition-colors cursor-pointer active:scale-95 flex items-center justify-center"
          title="Yenile"
        >
          <RefreshCw :class="['w-4 h-4', loading ? 'animate-spin' : '']" />
        </button>
        
        <button 
          @click="isAddModalOpen = true"
          class="flex-1 sm:flex-initial flex items-center justify-center gap-2 px-5 py-2.5 bg-[#991B1B] hover:bg-[#7F1D1D] text-white font-extrabold text-xs rounded-xl shadow-md shadow-red-950/10 transition-all cursor-pointer active:scale-95"
        >
          <Plus class="w-4 h-4" />
          <span>Yeni Masa Ekle</span>
        </button>
      </div>
    </div>

    <!-- Error state -->
    <div v-if="error" class="bg-red-50 text-[#991B1B] border border-red-100 rounded-3xl p-6 text-center shadow-sm">
      <AlertCircle class="w-10 h-10 mx-auto mb-3 text-red-500" />
      <h3 class="font-extrabold text-base mb-1">Hata Oluştu</h3>
      <p class="text-xs font-medium">{{ error }}</p>
      <button @click="fetchTables" class="mt-4 px-4 py-2 bg-[#991B1B] hover:bg-[#7F1D1D] text-white font-bold text-xs rounded-xl">Tekrar Dene</button>
    </div>

    <!-- Loading state -->
    <div v-else-if="loading && tables.length === 0" class="flex flex-col items-center justify-center py-20 bg-white rounded-3xl border border-slate-200/80 shadow-sm">
      <div class="w-10 h-10 border-3 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
      <p class="text-slate-500 font-semibold text-sm tracking-wide">Masalar yükleniyor...</p>
    </div>

    <!-- Empty state -->
    <div v-else-if="tables.length === 0" class="text-center py-20 bg-white rounded-3xl border border-slate-200/80 border-dashed shadow-sm">
      <Users class="w-12 h-12 text-slate-300 mx-auto mb-4" />
      <h2 class="text-lg font-bold text-slate-700">Masa Bulunmamaktadır</h2>
      <p class="text-slate-400 text-xs mt-2 font-medium">Henüz kayıtlı bir masa oluşturulmamış.</p>
      <button 
        @click="isAddModalOpen = true" 
        class="mt-5 px-5 py-2.5 bg-[#991B1B] hover:bg-[#7F1D1D] text-white font-extrabold text-xs rounded-xl shadow-md shadow-red-950/10 cursor-pointer"
      >
        İlk Masayı Ekle
      </button>
    </div>

    <!-- Tables Grid -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
      <div 
        v-for="table in tables" 
        :key="table.id"
        class="bg-white border border-slate-200/70 hover:border-slate-300 rounded-3xl p-5 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col justify-between"
      >
        <!-- Card Top -->
        <div class="flex items-center justify-between border-b border-slate-100 pb-3 mb-4">
          <div>
            <h2 class="text-base font-black text-slate-900">Masa {{ table.tableNo }}</h2>
            <span class="text-[9px] text-slate-400 font-bold uppercase tracking-wider">Durum: Aktif</span>
          </div>
          <button 
            @click="confirmDelete(table)"
            class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition-all cursor-pointer"
            title="Masayı Sil"
          >
            <Trash2 class="w-4.5 h-4.5" />
          </button>
        </div>

        <!-- Card Middle: QR Image Container -->
        <div class="bg-slate-50 border border-slate-100 rounded-2xl p-4 flex flex-col items-center justify-center min-h-[160px] relative overflow-hidden group mb-4">
          
          <div v-if="loadingQrs[table.id]" class="flex flex-col items-center">
            <div class="w-6 h-6 border-2 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-2"></div>
            <span class="text-[10px] text-slate-400 font-bold">Yükleniyor...</span>
          </div>
          
          <template v-else-if="qrCodeUrls[table.id]">
            <img 
              :src="qrCodeUrls[table.id]" 
              alt="Masa QR Kod" 
              class="w-32 h-32 object-contain transition-all duration-200 group-hover:scale-105"
            />
          </template>
          
          <div v-else class="text-center text-rose-500 py-3 flex flex-col items-center">
            <AlertCircle class="w-8 h-8 mb-2" />
            <span class="text-[10px] font-bold">QR Kod Alınamadı</span>
            <button @click="loadQrCode(table.id)" class="text-[9px] text-[#991B1B] underline mt-1 font-bold">Yeniden Dene</button>
          </div>

        </div>

        <!-- Card Bottom Actions -->
        <button 
          @click="downloadQrCode(table)"
          class="w-full py-2.5 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition-colors cursor-pointer flex items-center justify-center gap-2"
          :disabled="!qrCodeUrls[table.id]"
        >
          <Download class="w-4 h-4" />
          <span>QR Kodu İndir (PNG)</span>
        </button>
      </div>
    </div>

    <!-- Add Table Modal -->
    <div v-if="isAddModalOpen" class="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div @click="isAddModalOpen = false" class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm"></div>
      
      <div class="relative w-full max-w-sm bg-white rounded-3xl border border-slate-100 shadow-2xl p-6 animate-scale-in">
        <button @click="isAddModalOpen = false" class="absolute top-5 right-5 p-1.5 hover:bg-slate-100 rounded-lg text-slate-400 transition-colors cursor-pointer">
          <X class="w-4.5 h-4.5" />
        </button>

        <h3 class="text-base font-extrabold text-slate-900 mb-4">Yeni Masa Ekle</h3>

        <div v-if="addError" class="mb-4 bg-rose-50 text-[#991B1B] border border-rose-100 rounded-xl p-3 text-xs font-semibold flex items-center gap-2">
          <AlertCircle class="w-4 h-4 shrink-0 text-rose-600" />
          <p>{{ addError }}</p>
        </div>

        <form @submit.prevent="handleAddTable" class="space-y-4">
          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">MASA NUMARASI / İSMİ</label>
            <input 
              type="text" 
              v-model="newTableNo" 
              placeholder="Örn: 12, VIP-1, Bahçe-4" 
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
              required
              :disabled="addLoading"
              ref="tableInput"
            />
          </div>

          <button 
            type="submit" 
            :disabled="addLoading"
            class="w-full py-2.5 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-xl text-xs shadow-md shadow-red-950/10 transition-all cursor-pointer flex items-center justify-center gap-2"
          >
            <span v-if="addLoading" class="w-3.5 h-3.5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
            {{ addLoading ? 'Ekleniyor...' : 'Masayı Kaydet' }}
          </button>
        </form>
      </div>
    </div>

    <!-- Delete Confirmation Modal -->
    <div v-if="isDeleteModalOpen && tableToDelete" class="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div @click="isDeleteModalOpen = false" class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm"></div>
      
      <div class="relative w-full max-w-sm bg-white rounded-3xl border border-slate-100 shadow-2xl p-6 animate-scale-in">
        <h3 class="text-base font-extrabold text-slate-900 mb-2">Masayı Silmek İstiyor musunuz?</h3>
        <p class="text-xs text-slate-500 font-medium mb-5">
          <strong>Masa {{ tableToDelete.tableNo }}</strong> silinecektir. Bu masaya ait QR kod devre dışı kalacaktır. Bu işlem geri alınamaz.
        </p>

        <div class="flex items-center gap-3">
          <button 
            @click="isDeleteModalOpen = false"
            class="flex-1 py-2.5 bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs rounded-xl transition-all cursor-pointer"
            :disabled="deleteLoading"
          >
            İptal
          </button>
          
          <button 
            @click="handleDeleteTable"
            class="flex-1 py-2.5 bg-rose-600 hover:bg-rose-700 text-white font-bold text-xs rounded-xl transition-all cursor-pointer flex items-center justify-center gap-2"
            :disabled="deleteLoading"
          >
            <span v-if="deleteLoading" class="w-3.5 h-3.5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
            {{ deleteLoading ? 'Siliniyor...' : 'Masayı Sil' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Scale Modal Animation */
.animate-scale-in {
  animation: scaleIn 0.2s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

/* Toast Notification Animation */
.toast-enter-active, .toast-leave-active {
  transition: all 0.3s ease;
}
.toast-enter-from {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}
.toast-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}
</style>
