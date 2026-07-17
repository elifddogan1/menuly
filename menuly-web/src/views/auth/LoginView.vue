<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import authService from '../../api/authService';
import { 
  Mail, 
  Lock, 
  ArrowRight, 
  AlertTriangle,
  Utensils,
  Receipt,
  ChefHat
} from 'lucide-vue-next';

const router = useRouter();

const email = ref('');
const password = ref('');
const loading = ref(false);
const error = ref(null);

const handleLogin = async () => {
  if (!email.value || !password.value) {
    error.value = 'Lütfen e-posta adresi ve şifrenizi eksiksiz girin.';
    return;
  }

  loading.value = true;
  error.value = null;

  try {
    const response = await authService.login({
      email: email.value,
      password: password.value
    });

    const { token, tenantId, name } = response.data;
    
    // JWT token'ı ve tenantId'yi tarayıcı hafızasına kaydet
    localStorage.setItem('token', token);
    if (tenantId) {
      localStorage.setItem('tenant_id', tenantId);
    }
    if (name) {
      localStorage.setItem('user_email', name);
    }

    // Başarılı girişten sonra Kasa paneline yönlendir
    router.push('/staff/cashier');
  } catch (err) {
    console.error('Giriş hatası:', err);
    error.value = 'E-posta adresi veya şifre hatalı. Lütfen bilgilerinizi kontrol edip tekrar deneyin.';
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <!-- 
    ÖNEMLİ DEĞİŞİKLİK: 'fixed inset-0 z-50 w-full h-full' 
    Bu sınıflar, App.vue veya Router içindeki daraltıcı (container vb.) 
    sınıflardan kaçarak sayfanın ekranı %100 kaplamasını garanti eder.
  -->
  <div class="fixed inset-0 z-50 w-full h-full flex flex-col lg:flex-row font-sans bg-white overflow-y-auto lg:overflow-hidden">
    
    <!-- Sol Panel: Marka ve Bilgi (Sadece Masaüstünde Görünür, Ekranın Tam %50'sini alır) -->
    <div class="hidden lg:flex lg:flex-1 lg:w-1/2 bg-slate-900 relative overflow-hidden flex-col justify-center p-12 xl:p-24">
      <!-- Dekoratif Arka Plan Işıkları -->
      <div class="absolute -top-40 -left-40 w-[500px] h-[500px] bg-slate-800/50 rounded-full blur-3xl"></div>
      <div class="absolute -bottom-40 -right-40 w-[500px] h-[500px] bg-indigo-900/20 rounded-full blur-3xl"></div>
      <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-full h-full bg-[radial-gradient(circle_at_center,rgba(255,255,255,0.03)_1px,transparent_1px)] bg-[size:24px_24px]"></div>

      <div class="relative z-10 mb-10">
        <div class="w-16 h-16 bg-white rounded-2xl flex items-center justify-center text-slate-900 text-3xl font-black shadow-lg">
          M
        </div>
      </div>

      <div class="relative z-10 max-w-xl animate-slide-in">
        <h1 class="text-4xl xl:text-5xl font-black text-white leading-tight tracking-tight mb-6">
          Restoran operasyonlarınızı tek bir merkezden yönetin.
        </h1>
        <p class="text-slate-400 text-base xl:text-lg font-medium leading-relaxed mb-10">
          Menuly POS, KDS ve Garson Servis panellerine giriş yaparak siparişleri hızlandırın, müşteri deneyimini bir üst seviyeye taşıyın.
        </p>

        <!-- Modül Özeti -->
        <div class="flex flex-wrap gap-4 xl:gap-6">
          <div class="flex items-center gap-3 text-slate-300">
            <div class="p-2.5 bg-slate-800 rounded-xl"><Utensils class="w-5 h-5 text-slate-100" /></div>
            <span class="text-sm font-bold tracking-wide">Servis</span>
          </div>
          <div class="flex items-center gap-3 text-slate-300">
            <div class="p-2.5 bg-slate-800 rounded-xl"><Receipt class="w-5 h-5 text-slate-100" /></div>
            <span class="text-sm font-bold tracking-wide">Kasa (POS)</span>
          </div>
          <div class="flex items-center gap-3 text-slate-300">
            <div class="p-2.5 bg-slate-800 rounded-xl"><ChefHat class="w-5 h-5 text-slate-100" /></div>
            <span class="text-sm font-bold tracking-wide">Mutfak (KDS)</span>
          </div>
        </div>
      </div>

      <div class="absolute bottom-8 left-12 xl:left-24 z-10 text-slate-500 text-xs xl:text-sm font-semibold">
        &copy; {{ new Date().getFullYear() }} Menuly Systems. Tüm hakları saklıdır.
      </div>
    </div>

    <!-- Sağ Panel: Giriş Formu (Mobilde Tam Ekran, Masaüstünde Sağ %50) -->
    <div class="w-full lg:flex-1 lg:w-1/2 min-h-screen lg:min-h-full flex items-center justify-center p-6 sm:p-12 lg:p-24 bg-slate-50 relative">
      
      <!-- Mobilde Görünen Dekoratif Işıklar -->
      <div class="absolute top-0 right-0 w-64 h-64 bg-slate-200/50 rounded-full blur-3xl lg:hidden"></div>
      
      <div class="w-full max-w-md bg-white rounded-[2rem] border border-slate-200 shadow-xl shadow-slate-200/50 p-8 sm:p-10 z-10 animate-fade-in relative">
        
        <!-- Mobilde Görünen Logo -->
        <div class="lg:hidden text-center mb-8">
          <div class="w-16 h-16 bg-slate-900 mx-auto rounded-2xl flex items-center justify-center text-white text-3xl font-black shadow-lg shadow-slate-900/20 mb-4">
            M
          </div>
          <h2 class="text-2xl font-black text-slate-900 tracking-tight">Menuly Personel</h2>
          <p class="text-slate-500 text-xs sm:text-sm mt-1.5 font-medium">Yönetim ve Operasyon Panelleri</p>
        </div>

        <!-- Masaüstü Başlık -->
        <div class="hidden lg:block mb-10">
          <h2 class="text-3xl font-black text-slate-900 tracking-tight">Hoş Geldiniz</h2>
          <p class="text-slate-500 text-sm mt-2 font-medium">Lütfen personel bilgilerinizi girerek oturum açın.</p>
        </div>

        <!-- Hata Mesajı -->
        <div v-if="error" class="mb-6 bg-rose-50 border border-rose-200 rounded-2xl p-4 flex items-start gap-3 animate-fade-in">
          <AlertTriangle class="w-5 h-5 text-rose-600 shrink-0 mt-0.5" />
          <p class="text-sm font-semibold text-rose-800 leading-snug">{{ error }}</p>
        </div>

        <!-- Form -->
        <form @submit.prevent="handleLogin" class="space-y-5">
          <!-- E-posta -->
          <div>
            <label class="block text-xs font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">E-Posta Adresı</label>
            <div class="relative group">
              <Mail class="absolute left-4 top-3.5 w-5 h-5 text-slate-400 group-focus-within:text-slate-900 transition-colors" />
              <input 
                type="email" 
                v-model="email" 
                placeholder="ornek@menuly.com" 
                class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-200 rounded-2xl text-sm font-bold text-slate-900 placeholder:text-slate-400 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900 focus:bg-white transition-all duration-200"
                required
              />
            </div>
          </div>

          <!-- Şifre -->
          <div>
            <label class="block text-xs font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">Şıfre</label>
            <div class="relative group">
              <Lock class="absolute left-4 top-3.5 w-5 h-5 text-slate-400 group-focus-within:text-slate-900 transition-colors" />
              <input 
                type="password" 
                v-model="password" 
                placeholder="••••••••" 
                class="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-slate-200 rounded-2xl text-sm font-bold text-slate-900 placeholder:text-slate-400 outline-none focus:border-slate-900 focus:ring-1 focus:ring-slate-900 focus:bg-white transition-all duration-200"
                required
              />
            </div>
          </div>

          <!-- Gönder Butonu -->
          <div class="pt-4">
            <button 
              type="submit" 
              :disabled="loading" 
              class="w-full py-4 bg-slate-900 hover:bg-slate-800 disabled:opacity-70 text-white font-bold rounded-2xl text-sm sm:text-base shadow-lg shadow-slate-900/20 transition-all duration-300 flex items-center justify-center gap-2 cursor-pointer active:scale-95 group"
            >
              <template v-if="loading">
                <span class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
                Oturum Açılıyor...
              </template>
              <template v-else>
                Sisteme Giriş Yap
                <ArrowRight class="w-5 h-5 group-hover:translate-x-1 transition-transform" />
              </template>
            </button>
          </div>
        </form>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* Yumuşak Giriş Animasyonları */
.animate-fade-in {
  animation: fadeIn 0.5s ease-out forwards;
}
.animate-slide-in {
  animation: slideIn 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}
</style>