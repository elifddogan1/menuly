<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import authService from '../../api/authService';

const router = useRouter();

const email = ref('');
const password = ref('');
const loading = ref(false);
const error = ref(null);

const handleLogin = async () => {
  if (!email.value || !password.value) {
    error.value = 'Lütfen e-posta ve şifrenizi girin.';
    return;
  }

  loading.value = true;
  error.value = null;

  try {
    const response = await authService.login({
      email: email.value,
      password: password.value
    });

    const { token, tenantId } = response.data;
    
    // JWT token'ı ve tenantId'yi tarayıcı hafızasına kaydet
    localStorage.setItem('token', token);
    if (tenantId) {
      localStorage.setItem('tenant_id', tenantId);
    }

    // Başarılı girişten sonra Kasa paneline yönlendir
    router.push('/staff/cashier');
  } catch (err) {
    console.error('Giriş hatası:', err);
    error.value = 'E-posta adresi veya şifre hatalı. Lütfen kontrol edip tekrar deneyin.';
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-slate-50 font-sans p-4 relative overflow-hidden">
    <!-- Background blur spots -->
    <div class="absolute -top-40 -right-40 w-96 h-96 bg-red-800/10 rounded-full blur-3xl"></div>
    <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-red-950/15 rounded-full blur-3xl"></div>

    <div class="w-full max-w-md bg-white rounded-3xl border border-slate-100 shadow-xl shadow-slate-100/50 p-8 z-10">
      <div class="text-center mb-8">
        <!-- Logo -->
        <div class="w-16 h-16 bg-gradient-to-tr from-[#991B1B] to-[#7F1D1D] rounded-2xl inline-flex items-center justify-center text-white text-3xl font-extrabold shadow-lg shadow-red-900/20 mb-4">
          M
        </div>
        <h1 class="text-2xl font-black text-slate-900">Menuly Personel</h1>
        <p class="text-slate-400 text-sm mt-1.5 font-medium">Yönetim ve Operasyon Panelleri Girişi</p>
      </div>

      <!-- Error Message -->
      <div v-if="error" class="mb-5 bg-red-50 text-[#991B1B] border border-red-100 rounded-2xl p-4 text-sm font-semibold flex items-start gap-2">
        <span>⚠️</span>
        <p class="flex-1">{{ error }}</p>
      </div>

      <!-- Form -->
      <form @submit.prevent="handleLogin" class="space-y-5">
        <div>
          <label class="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">E-POSTA</label>
          <input 
            type="email" 
            v-model="email" 
            placeholder="örnek@menuly.com" 
            class="w-full px-4 py-3.5 bg-slate-50 border border-slate-200 rounded-xl text-sm font-medium outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
            required
          />
        </div>

        <div>
          <label class="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">ŞİFRE</label>
          <input 
            type="password" 
            v-model="password" 
            placeholder="••••••••" 
            class="w-full px-4 py-3.5 bg-slate-50 border border-slate-200 rounded-xl text-sm font-medium outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
            required
          />
        </div>

        <button 
          type="submit" 
          :disabled="loading" 
          class="w-full py-4 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-full text-base shadow-lg shadow-red-900/20 transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer pt-4"
        >
          <span v-if="loading" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
          {{ loading ? 'Giriş Yapılıyor...' : 'Giriş Yap' }}
        </button>
      </form>
    </div>
  </div>
</template>
