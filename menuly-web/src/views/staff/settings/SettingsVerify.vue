<script setup>
import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import tenantService from '../../../api/tenantService';
import { Lock, ShieldAlert, ArrowLeft, ShieldCheck } from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();

const password = ref('');
const loading = ref(false);
const error = ref(null);
const success = ref(false);

const handleVerify = async () => {
  if (!password.value) {
    error.value = 'Lütfen ayarlar şifresini girin.';
    return;
  }

  loading.value = true;
  error.value = null;

  try {
    // Sadece şifreyi backend'e gönderip doğruluyoruz
    await tenantService.verifySettingsPassword(password.value);

    // Sudo doğrulamayı sessionStorage'a kaydet (sekme kapanınca silinir)
    sessionStorage.setItem('settings_verified', 'true');
    success.value = true;

    // Hedef sayfaya yönlendir
    setTimeout(() => {
      const redirectPath = route.query.redirect || '/staff/settings/tables';
      router.push(redirectPath);
    }, 800);
  } catch (err) {
    console.error('Yönetici doğrulama hatası:', err);
    error.value = 'Hatalı yönetici şifresi. Lütfen tekrar deneyin.';
  } finally {
    loading.value = false;
  }
};

const goBack = () => {
  router.push('/staff/cashier');
};
</script>

<template>
  <div class="min-h-[80vh] flex items-center justify-center p-4 bg-slate-50 font-sans">
    <div class="w-full max-w-md bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50 p-8 relative overflow-hidden">
      <!-- Decorator lines -->
      <div class="absolute -top-10 -right-10 w-32 h-32 bg-red-800/5 rounded-full blur-2xl"></div>
      
      <!-- Back button -->
      <button 
        @click="goBack" 
        class="absolute top-6 left-6 p-2 bg-slate-50 hover:bg-slate-100 text-slate-500 rounded-xl transition-all flex items-center justify-center cursor-pointer active:scale-95"
        title="Geri Dön"
      >
        <ArrowLeft class="w-4 h-4" />
      </button>

      <div class="text-center mt-6 mb-8">
        <!-- Logo/Shield Icon -->
        <div 
          class="w-16 h-16 rounded-2xl inline-flex items-center justify-center text-white shadow-lg mb-4 transition-all duration-300"
          :class="success ? 'bg-emerald-600 shadow-emerald-950/20' : 'bg-[#991B1B] shadow-red-900/20'"
        >
          <ShieldCheck v-if="success" class="w-8 h-8 animate-bounce" />
          <Lock v-else class="w-8 h-8" />
        </div>
        <h1 class="text-xl font-black text-slate-900">Yönetici Doğrulaması</h1>
        <p class="text-slate-400 text-xs mt-1.5 font-medium px-4">
          Ayarlar sekmesine girmek için lütfen yöneticinize özel ayarlar şifresini girin.
        </p>
      </div>

      <!-- Error Message -->
      <div v-if="error" class="mb-5 bg-rose-50 text-[#991B1B] border border-rose-100 rounded-2xl p-4 text-xs font-semibold flex items-start gap-2.5">
        <ShieldAlert class="w-4 h-4 shrink-0 text-rose-600" />
        <p class="flex-1">{{ error }}</p>
      </div>

      <!-- Success Message -->
      <div v-if="success" class="mb-5 bg-emerald-50 text-emerald-800 border border-emerald-100 rounded-2xl p-4 text-xs font-semibold flex items-center gap-2.5">
        <span class="w-2 h-2 rounded-full bg-emerald-500 animate-ping"></span>
        <p class="flex-1">Giriş Başarılı! Yönlendiriliyorsunuz...</p>
      </div>

      <!-- Form -->
      <form @submit.prevent="handleVerify" class="space-y-5">
        <div>
          <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-2">YÖNETİCİ ŞİFRESİ</label>
          <input 
            type="password" 
            v-model="password" 
            placeholder="Yönetici şifrenizi girin" 
            class="w-full px-4 py-3.5 bg-slate-50 border border-slate-200 rounded-xl text-center text-lg font-black tracking-widest outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
            required
            :disabled="loading || success"
            ref="passwordInput"
            autocomplete="current-password"
            autofocus
          />
        </div>

        <button 
          type="submit" 
          :disabled="loading || success" 
          class="w-full py-3.5 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-xl text-sm shadow-md shadow-red-950/10 transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer animate-pulse"
        >
          <span v-if="loading" class="w-4 h-4 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
          {{ loading ? 'Doğrulanıyor...' : 'Ayarları Aç' }}
        </button>
      </form>

      <div class="text-center mt-6">
        <button 
          @click="goBack" 
          class="text-xs font-semibold text-slate-400 hover:text-slate-600 transition-colors cursor-pointer"
        >
          Doğrulamayı İptal Et ve Panellere Dön
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
</style>
