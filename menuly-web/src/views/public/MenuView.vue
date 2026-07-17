<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCart } from '../../composables/useCart';
import catalogService from '../../api/catalogService';
import orderService from '../../api/orderService';
import tenantService from '../../api/tenantService';
import BaseDrawer from '../../components/base/BaseDrawer.vue';
import ProductOptionsModal from '../../components/shared/ProductOptionsModal.vue';
import { 
  ShoppingBag, 
  ChevronLeft, 
  Utensils, 
  Plus, 
  Minus, 
  CreditCard, 
  Image as ImageIcon,
  History,
  X,
  MapPin,
  Info
} from 'lucide-vue-next';

const route = useRoute();
const router = useRouter();
const { cart, addToCart, updateQuantity, clearCart, total: cartTotal } = useCart();

const tenantId = route.params.tenantId;
const tableNo = ref(localStorage.getItem('table_no') || '9');

const categories = ref([]);
const products = ref([]);
const groupedProducts = ref({});
const loading = ref(true);
const error = ref(null);

const activeCategoryId = ref('');
const observer = ref(null);
const isManualScrolling = ref(false);

const productDrawerVisible = ref(false);
const selectedProduct = ref(null);

const cartDrawerVisible = ref(false);
const ordering = ref(false);
const orderNote = ref('');

const tenantInfo = ref(null);
const paymentModalVisible = ref(false);
const paymentSuccess = ref(false);
const processingPayment = ref(false);
const cardName = ref('');
const cardNumber = ref('');
const cardExpiry = ref('');
const cardCvv = ref('');

onMounted(async () => {
  try {
    const [catRes, prodRes, tenantRes] = await Promise.all([
      catalogService.getPublicCategories(tenantId),
      catalogService.getPublicProducts(tenantId),
      tenantService.getPublicTenant(tenantId)
    ]);
    
    categories.value = catRes.data;
    products.value = prodRes.data.filter(p => p.available);
    tenantInfo.value = tenantRes.data;

    const groups = {};
    categories.value.forEach(cat => {
      groups[cat.id] = products.value.filter(p => p.categoryId === cat.id);
    });
    groupedProducts.value = groups;

    if (categories.value.length > 0) {
      activeCategoryId.value = categories.value[0].id;
    }

    nextTick(() => {
      setupScrollspy();
    });

  } catch (err) {
    console.error('Menü yüklenirken hata oluştu:', err);
    error.value = 'Menü şu anda yüklenemiyor. Lütfen daha sonra tekrar deneyin.';
  } finally {
    loading.value = false;
  }
});

// Yatay navigasyonu yumuşakça kaydıran fonksiyon
const scrollNavToItem = (id) => {
  const navItem = document.getElementById(`nav-item-${id}`);
  const navContainer = document.getElementById('category-nav-container');
  if (navItem && navContainer) {
    const scrollLeft = navItem.offsetLeft - (navContainer.clientWidth / 2) + (navItem.clientWidth / 2);
    navContainer.scrollTo({ left: scrollLeft, behavior: 'smooth' });
  }
};

const setupScrollspy = () => {
  const options = {
    root: null,
    rootMargin: '-180px 0px -60% 0px',
    threshold: 0
  };

  observer.value = new IntersectionObserver((entries) => {
    if (isManualScrolling.value) return;

    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const id = entry.target.dataset.categoryId;
        activeCategoryId.value = id;
        scrollNavToItem(id);
      }
    });
  }, options);

  categories.value.forEach(cat => {
    const el = document.getElementById(`category-section-${cat.id}`);
    if (el) observer.value.observe(el);
  });
};

const scrollToCategory = (categoryId) => {
  isManualScrolling.value = true;
  activeCategoryId.value = categoryId;
  
  const el = document.getElementById(`category-section-${categoryId}`);
  const headerEl = document.getElementById('main-sticky-header');
  
  if (el && headerEl) {
    // Sabit üst barın o anki yüksekliğini DİNAMİK olarak alıyoruz (Ekran küçülüp büyüse de sorun çıkarmaz)
    const headerHeight = headerEl.offsetHeight; 
    const offset = headerHeight + 16; // Header yüksekliği + 16px ekstra nefes alma boşluğu
    
    const bodyRect = document.body.getBoundingClientRect().top;
    const elementRect = el.getBoundingClientRect().top;
    const offsetPosition = (elementRect - bodyRect) - offset;

    window.scrollTo({
      top: offsetPosition,
      behavior: 'smooth'
    });

    scrollNavToItem(categoryId);
  }

  setTimeout(() => {
    isManualScrolling.value = false;
  }, 800);
};

const openProductDetails = (product) => {
  selectedProduct.value = product;
  productDrawerVisible.value = true;
};

const handleAddToCart = (configuredItem) => {
  addToCart(configuredItem);
  productDrawerVisible.value = false;
};

const handleOrderNow = async () => {
  const activeSessionId = localStorage.getItem('active_session_id');
  if (!activeSessionId) {
    alert('Aktif masa oturumu bulunamadı. Lütfen masadaki QR kodu tekrar taratın.');
    return;
  }

  if (cart.value.length === 0) return;

  if (tenantInfo.value?.paymentFlowType === 'PRE_PAYMENT' && !paymentSuccess.value) {
    cartDrawerVisible.value = false;
    paymentModalVisible.value = true;
    return;
  }

  ordering.value = true;
  try {
    const payload = {
      tableSessionId: activeSessionId,
      orderNote: orderNote.value,
      items: cart.value.map(item => ({
        productId: item.id,
        quantity: item.quantity,
        options: item.choices.map(c => ({
          optionValueId: c.valueId
        }))
      }))
    };

    const response = await orderService.createPublicOrder(tenantId, payload);
    const createdOrder = response.data;
    
    clearCart();
    orderNote.value = '';
    cartDrawerVisible.value = false;
    paymentSuccess.value = false;

    router.push(`/menu/${tenantId}/orders/${createdOrder.id}`);
  } catch (err) {
    console.error('Sipariş oluşturulamadı:', err);
    alert('Siparişiniz iletilemedi. Lütfen tekrar deneyin.');
  } finally {
    ordering.value = false;
  }
};

const handleMockPayment = async () => {
  if (!cardNumber.value || !cardExpiry.value || !cardCvv.value) {
    alert('Lütfen kart bilgilerini eksiksiz girin.');
    return;
  }
  
  processingPayment.value = true;
  setTimeout(async () => {
    processingPayment.value = false;
    paymentSuccess.value = true;
    paymentModalVisible.value = false;
    await handleOrderNow();
  }, 1500);
};

const cartCount = computed(() => cart.value.reduce((sum, item) => sum + item.quantity, 0));

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};
</script>

<template>
  <!-- Responsive Kapsayıcı: Sınırlamalar kaldırıldı, tam genişlik (w-full) sağlandı -->
  <div class="w-full min-h-screen bg-slate-50 font-sans text-slate-900 pb-28 relative">
    
    <!-- DİNAMİK YÜKSEKLİKLİ SABİT ÜST BAR (Tüm Ekranlarda Ortalanır) -->
    <div id="main-sticky-header" class="sticky top-0 z-40 w-full bg-white/95 backdrop-blur-xl border-b border-slate-200/60 shadow-[0_4px_20px_rgba(0,0,0,0.02)]">
      <div class="max-w-7xl mx-auto">
        <!-- Restoran Bilgisi -->
        <header class="px-4 sm:px-6 lg:px-8 pt-5 pb-2.5 flex justify-between items-center">
          <div>
            <p class="text-[11px] text-slate-500 font-bold uppercase tracking-wider mb-0.5">Hoş Geldiniz</p>
            <h1 class="text-xl md:text-2xl font-black text-slate-900 tracking-tight">{{ tenantInfo?.name || 'Menuly Restaurant' }}</h1>
            <div class="flex items-center gap-1.5 text-slate-700 font-semibold text-xs mt-1 bg-slate-100 w-max px-2.5 py-1 rounded-lg border border-slate-200/40">
              <MapPin class="w-3.5 h-3.5 text-slate-500" />
              Masa {{ tableNo }}
            </div>
          </div>
          <button 
            @click="router.push(`/menu/${tenantId}/orders`)" 
            class="flex flex-col items-center justify-center w-11 h-11 md:w-12 md:h-12 rounded-2xl bg-white text-slate-600 hover:bg-slate-50 transition-colors shadow-[0_2px_10px_rgba(0,0,0,0.04)] border border-slate-200 active:scale-95 cursor-pointer"
          >
            <History class="w-5 h-5" />
          </button>
        </header>

        <!-- Kategori Navigasyonu -->
        <nav class="py-2.5 relative">
          <div 
            id="category-nav-container"
            class="flex overflow-x-auto gap-2 px-4 sm:px-6 lg:px-8 scrollbar-hide snap-x items-center"
          >
            <button
              v-for="cat in categories"
              :key="cat.id"
              :id="`nav-item-${cat.id}`"
              @click="scrollToCategory(cat.id)"
              class="snap-start flex-shrink-0 px-4 md:px-5 py-2 md:py-2.5 rounded-xl text-[14px] md:text-[15px] font-semibold transition-all duration-300 cursor-pointer whitespace-nowrap"
              :class="activeCategoryId === cat.id 
                ? 'bg-slate-900 text-white shadow-md shadow-slate-900/20' 
                : 'bg-transparent text-slate-500 hover:text-slate-900 hover:bg-slate-100'"
            >
              {{ cat.name }}
            </button>
            <div class="w-4 sm:w-6 lg:w-8 flex-shrink-0"></div>
          </div>
        </nav>
      </div>
    </div>

    <!-- Menü İçeriği - Responsive Izgara (Grid) Sistemi -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-5 md:mt-8">
      <div v-if="loading" class="flex flex-col items-center justify-center py-32 text-slate-400">
        <div class="w-10 h-10 border-3 border-slate-200 border-t-slate-900 rounded-full animate-spin mb-4"></div>
        <p class="font-semibold text-sm">Menü hazırlanıyor...</p>
      </div>

      <div v-else-if="error" class="flex flex-col items-center justify-center py-32 text-center">
        <Info class="w-12 h-12 text-rose-300 mb-3" />
        <p class="text-rose-500 font-medium text-sm">{{ error }}</p>
      </div>

      <div v-else class="space-y-10 md:space-y-14">
        <section
          v-for="cat in categories"
          :key="cat.id"
          :id="`category-section-${cat.id}`"
          :data-category-id="cat.id"
        >
          <h2 class="text-lg md:text-2xl font-black text-slate-900 mb-4 md:mb-6 px-1 tracking-tight">{{ cat.name }}</h2>
          
          <!-- Responsive Ürün Grid'i -->
          <!-- Mobil: 2 kolon, Tablet: 3-4 kolon, Laptop: 5 kolon, Geniş Ekran: 6 kolon -->
          <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6 gap-3 sm:gap-4 md:gap-5">
            <button
              v-for="product in groupedProducts[cat.id]"
              :key="product.id"
              @click="openProductDetails(product)"
              class="bg-white rounded-[1.5rem] p-3 md:p-4 flex flex-col h-[260px] md:h-[280px] shadow-[0_2px_15px_rgba(0,0,0,0.03)] border border-slate-100 transition-all hover:shadow-xl active:scale-[0.98] cursor-pointer relative overflow-hidden group text-left w-full"
            >
              <div class="w-full h-32 md:h-36 rounded-xl overflow-hidden bg-slate-50 shrink-0 relative mb-3">
                <img 
                  v-if="product.imageUrl" 
                  :src="product.imageUrl" 
                  class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105" 
                  alt="Product Image"
                />
                <div v-else class="w-full h-full flex items-center justify-center text-slate-300 bg-slate-100">
                  <ImageIcon class="w-8 h-8 opacity-50" />
                </div>
              </div>
              
              <div class="flex flex-col flex-1 min-w-0 w-full">
                <h3 class="text-sm md:text-base font-bold text-slate-800 leading-snug line-clamp-2 min-w-0">{{ product.name }}</h3>
                <p class="text-[11px] md:text-[12px] text-slate-500 line-clamp-2 mt-1 leading-relaxed">{{ product.description }}</p>
                
                <div class="mt-auto flex justify-between items-center pt-2">
                  <span class="text-slate-900 font-black text-sm md:text-base tracking-tight">{{ formatCurrency(product.price) }}</span>
                  <div class="w-8 h-8 md:w-9 md:h-9 rounded-full bg-slate-900 text-white flex items-center justify-center shadow-md shadow-slate-900/20 group-hover:bg-slate-800 transition-colors shrink-0">
                    <Plus class="w-4 h-4 md:w-5 md:h-5" />
                  </div>
                </div>
              </div>
            </button>
            
            <div v-if="!groupedProducts[cat.id] || groupedProducts[cat.id].length === 0" class="col-span-full text-center text-slate-400 text-sm font-medium py-10 border border-dashed border-slate-200 rounded-2xl w-full">
              Bu kategoride ürün bulunmuyor.
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- Yüzen Sepet Butonu (Responsive Konumlandırma) -->
    <!-- Mobilde altta ortalanmış, Masaüstünde sağ alt köşede yüzer halde -->
    <div v-if="cartCount > 0" class="fixed bottom-6 left-4 right-4 sm:left-auto sm:right-6 lg:right-10 z-40 animate-slide-up pointer-events-none">
      <button 
        @click="cartDrawerVisible = true" 
        class="w-full sm:w-[360px] md:w-[400px] pointer-events-auto bg-slate-900 text-white rounded-2xl p-4 md:p-5 flex items-center justify-between shadow-[0_10px_40px_rgba(15,23,42,0.4)] transition-transform hover:bg-slate-800 active:scale-[0.98] cursor-pointer"
      >
        <div class="flex items-center gap-3 md:gap-4">
          <div class="w-10 h-10 md:w-11 md:h-11 bg-white/20 rounded-xl flex items-center justify-center font-black text-base md:text-lg shadow-inner">
            {{ cartCount }}
          </div>
          <span class="font-bold text-sm md:text-base tracking-wide">Sepeti Görüntüle</span>
        </div>
        <span class="font-black text-lg md:text-xl">{{ formatCurrency(cartTotal) }}</span>
      </button>
    </div>

    <!-- Product Options Modal -->
    <ProductOptionsModal
      :visible="productDrawerVisible"
      :product="selectedProduct"
      layout="drawer"
      @close="productDrawerVisible = false"
      @confirm="handleAddToCart"
    />

    <!-- Cart Drawer -->
    <BaseDrawer :visible="cartDrawerVisible" @close="cartDrawerVisible = false">
      <div class="text-slate-900 flex flex-col h-[85vh] max-w-lg mx-auto w-full">
        <div class="flex justify-between items-center mb-6 px-1">
          <button @click="cartDrawerVisible = false" class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-100 text-slate-600 hover:bg-slate-200 transition-colors cursor-pointer">
            <ChevronLeft class="w-5 h-5" />
          </button>
          <div class="text-center">
            <h2 class="text-lg md:text-xl font-black tracking-tight">Sipariş Özeti</h2>
            <p class="text-xs md:text-sm text-slate-500 font-bold">Masa {{ tableNo }}</p>
          </div>
          <div class="w-10"></div> 
        </div>

        <div v-if="cart.length === 0" class="flex flex-col items-center justify-center py-24 text-slate-400">
          <ShoppingBag class="w-20 h-20 md:w-24 md:h-24 mb-4 text-slate-200" />
          <p class="font-semibold text-sm md:text-base">Sepetiniz şu an boş.</p>
        </div>

        <div v-else class="flex-1 overflow-y-auto pb-6 scrollbar-hide px-1">
          <div class="space-y-3 mb-6">
            <div 
              v-for="(item, index) in cart" 
              :key="index" 
              class="flex gap-4 items-center p-4 bg-white border border-slate-100 shadow-sm rounded-2xl"
            >
              <div class="flex-1 min-w-0">
                <h4 class="font-bold text-[14px] md:text-[15px] text-slate-900 leading-tight truncate">{{ item.name }}</h4>
                <div v-if="item.choices.length > 0" class="text-[11px] md:text-[12px] font-medium text-slate-500 mt-1 line-clamp-2 leading-relaxed">
                  <span v-for="(choice, cIdx) in item.choices" :key="cIdx">
                    {{ choice.valueName }}<span v-if="cIdx < item.choices.length - 1">, </span>
                  </span>
                </div>
                <div class="text-slate-900 font-black text-sm md:text-base mt-1.5">{{ formatCurrency(item.totalPrice) }}</div>
              </div>
              
              <div class="flex items-center gap-3 bg-slate-50 rounded-full p-1 border border-slate-200 shrink-0">
                <button @click="updateQuantity(index, item.quantity - 1)" class="w-8 h-8 md:w-9 md:h-9 flex items-center justify-center rounded-full bg-white text-slate-700 shadow-sm font-bold active:scale-95 cursor-pointer">
                  <Minus class="w-4 h-4" />
                </button>
                <span class="text-sm md:text-base font-black w-5 text-center">{{ item.quantity }}</span>
                <button @click="updateQuantity(index, item.quantity + 1)" class="w-8 h-8 md:w-9 md:h-9 flex items-center justify-center rounded-full bg-slate-900 text-white shadow-sm font-bold active:scale-95 cursor-pointer">
                  <Plus class="w-4 h-4" />
                </button>
              </div>
            </div>
          </div>

          <div class="mb-6 px-1">
            <h4 class="font-bold text-sm md:text-base text-slate-800 mb-2 flex items-center gap-1.5">
              <Utensils class="w-4 h-4 md:w-5 md:h-5 text-slate-400" /> Sipariş Notu
            </h4>
            <textarea 
              v-model="orderNote" 
              rows="2"
              placeholder="Mutfak için bir not yazın (örn: Acısız olsun)..." 
              class="w-full bg-slate-50 border border-slate-200 rounded-xl px-4 py-3 text-sm md:text-base font-medium outline-none focus:border-slate-800 focus:bg-white transition-all resize-none placeholder:text-slate-400"
            ></textarea>
          </div>

          <div class="space-y-3 bg-slate-50 rounded-2xl p-4 md:p-5 border border-slate-100">
            <div class="flex justify-between text-sm md:text-base font-semibold text-slate-500">
              <span>Ara Toplam</span>
              <span class="text-slate-700">{{ formatCurrency(cartTotal) }}</span>
            </div>
            <div class="flex justify-between items-end pt-3 border-t border-slate-200">
              <span class="text-sm md:text-base font-bold text-slate-800">Toplam Ödeme</span>
              <span class="text-xl md:text-2xl font-black text-slate-900">{{ formatCurrency(cartTotal) }}</span>
            </div>
          </div>

          <div class="mt-6">
            <button 
              @click="handleOrderNow" 
              :disabled="ordering" 
              class="w-full bg-slate-900 hover:bg-slate-800 disabled:opacity-70 text-white py-4 md:py-5 rounded-2xl font-bold text-base md:text-lg shadow-lg shadow-slate-900/20 transition-all active:scale-95 flex items-center justify-center gap-2 cursor-pointer"
            >
              <span v-if="ordering" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
              {{ ordering ? 'Sipariş İletiliyor...' : 'Siparişi Onayla' }}
            </button>
          </div>
        </div>
      </div>
    </BaseDrawer>

    <!-- Payment Drawer -->
    <BaseDrawer :visible="paymentModalVisible" @close="paymentModalVisible = false">
      <div class="text-slate-900 flex flex-col h-[85vh] max-w-lg mx-auto w-full">
        <div class="flex justify-between items-center mb-6">
          <button @click="paymentModalVisible = false" class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-100 text-slate-600 hover:bg-slate-200 transition-colors cursor-pointer">
            <X class="w-5 h-5" />
          </button>
          <div class="text-center flex-1">
            <h2 class="text-lg md:text-xl font-black tracking-tight">Güvenli Ödeme</h2>
            <p class="text-xs md:text-sm text-slate-400 font-bold uppercase tracking-wider mt-0.5">Siparişi Tamamla</p>
          </div>
          <div class="w-10"></div>
        </div>

        <div class="flex-1 overflow-y-auto space-y-6 md:space-y-8 pb-6 px-1 scrollbar-hide">
          <div class="bg-slate-900 rounded-2xl p-5 md:p-8 flex flex-col gap-1 shadow-lg shadow-slate-900/20 relative overflow-hidden">
            <div class="absolute -right-4 -top-4 w-24 h-24 md:w-32 md:h-32 bg-white/5 rounded-full blur-xl"></div>
            <span class="text-xs md:text-sm font-bold text-slate-400 uppercase tracking-widest relative z-10">Ödenecek Tutar</span>
            <span class="text-3xl md:text-4xl font-black text-white tracking-tight relative z-10">{{ formatCurrency(cartTotal) }}</span>
          </div>

          <div class="space-y-4 md:space-y-5">
            <div>
              <label class="block text-xs md:text-sm font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">Kart Sahibi</label>
              <input 
                type="text" 
                v-model="cardName" 
                placeholder="AD SOYAD" 
                class="w-full px-4 py-3.5 md:py-4 bg-slate-50 border border-slate-200 rounded-xl text-sm md:text-base font-bold outline-none focus:border-slate-800 focus:bg-white transition-colors uppercase placeholder:text-slate-400"
              />
            </div>

            <div>
              <label class="block text-xs md:text-sm font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">Kart Numarası</label>
              <div class="relative">
                <CreditCard class="absolute right-4 top-3.5 md:top-4 w-5 h-5 text-slate-400" />
                <input 
                  type="text" 
                  v-model="cardNumber" 
                  placeholder="0000 0000 0000 0000" 
                  class="w-full pl-4 pr-12 py-3.5 md:py-4 bg-slate-50 border border-slate-200 rounded-xl text-sm md:text-base font-bold outline-none focus:border-slate-800 focus:bg-white transition-colors placeholder:text-slate-400"
                  maxlength="19"
                />
              </div>
            </div>

            <div class="grid grid-cols-2 gap-4 md:gap-5">
              <div>
                <label class="block text-xs md:text-sm font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">Son Kullanma</label>
                <input 
                  type="text" 
                  v-model="cardExpiry" 
                  placeholder="AA/YY" 
                  class="w-full px-4 py-3.5 md:py-4 bg-slate-50 border border-slate-200 rounded-xl text-sm md:text-base font-bold outline-none focus:border-slate-800 focus:bg-white transition-colors placeholder:text-slate-400 text-center"
                  maxlength="5"
                />
              </div>
              <div>
                <label class="block text-xs md:text-sm font-bold text-slate-500 uppercase tracking-wider mb-2 pl-1">CVV</label>
                <input 
                  type="password" 
                  v-model="cardCvv" 
                  placeholder="***" 
                  class="w-full px-4 py-3.5 md:py-4 bg-slate-50 border border-slate-200 rounded-xl text-sm md:text-base font-bold outline-none focus:border-slate-800 focus:bg-white transition-colors placeholder:text-slate-400 text-center tracking-widest"
                  maxlength="3"
                />
              </div>
            </div>
          </div>

          <button
            @click="handleMockPayment"
            :disabled="processingPayment"
            class="w-full py-4 md:py-5 bg-slate-900 hover:bg-slate-800 disabled:opacity-70 text-white font-bold rounded-2xl text-base md:text-lg shadow-lg shadow-slate-900/20 transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer mt-2 md:mt-4 active:scale-95"
          >
            <span v-if="processingPayment" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
            {{ processingPayment ? 'Ödeme İşleniyor...' : `Ödemeyi Tamamla` }}
          </button>
        </div>
      </div>
    </BaseDrawer>
  </div>
</template>

<style scoped>
.scrollbar-hide::-webkit-scrollbar {
    display: none;
}
.scrollbar-hide {
    -ms-overflow-style: none;
    scrollbar-width: none;
}

.animate-slide-up {
  animation: slideUp 0.4s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

@keyframes slideUp {
  from { transform: translateY(100px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}
</style>