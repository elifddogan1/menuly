<script setup>
import { ref, onMounted, computed, watch, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useCart } from '../../composables/useCart';
import catalogService from '../../api/catalogService';
import orderService from '../../api/orderService';
import BaseDrawer from '../../components/base/BaseDrawer.vue';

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
const selectedOptions = ref({}); 
const quantity = ref(1);

const cartDrawerVisible = ref(false);
const ordering = ref(false);
const orderNote = ref('');

onMounted(async () => {
  try {
    const [catRes, prodRes] = await Promise.all([
      catalogService.getPublicCategories(tenantId),
      catalogService.getPublicProducts(tenantId)
    ]);
    
    categories.value = catRes.data;
    products.value = prodRes.data.filter(p => p.available);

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

const setupScrollspy = () => {
  const options = {
    root: null,
    rootMargin: '-120px 0px -70% 0px',
    threshold: 0
  };

  observer.value = new IntersectionObserver((entries) => {
    if (isManualScrolling.value) return;

    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const id = entry.target.dataset.categoryId;
        activeCategoryId.value = id;
        
        const navItem = document.getElementById(`nav-item-${id}`);
        if (navItem) {
          navItem.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'center' });
        }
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
  if (el) {
    const offset = 140; 
    const bodyRect = document.body.getBoundingClientRect().top;
    const elementRect = el.getBoundingClientRect().top;
    const elementPosition = elementRect - bodyRect;
    const offsetPosition = elementPosition - offset;

    window.scrollTo({
      top: offsetPosition,
      behavior: 'smooth'
    });

    const navItem = document.getElementById(`nav-item-${categoryId}`);
    if (navItem) {
      navItem.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'center' });
    }
  }

  setTimeout(() => {
    isManualScrolling.value = false;
  }, 1000);
};

const openProductDetails = (product) => {
  selectedProduct.value = product;
  quantity.value = 1;
  
  const initialOptions = {};
  if (product.options) {
    product.options.forEach(opt => {
      if (opt.type === 'SINGLE' && opt.values && opt.values.length > 0) {
        initialOptions[opt.id] = opt.values[0].id;
      } else if (opt.type === 'MULTIPLE') {
        initialOptions[opt.id] = [];
      }
    });
  }
  selectedOptions.value = initialOptions;
  productDrawerVisible.value = true;
};

const computedProductPrice = computed(() => {
  if (!selectedProduct.value) return 0;
  let price = Number(selectedProduct.value.price);
  
  if (selectedProduct.value.options) {
    selectedProduct.value.options.forEach(opt => {
      const selected = selectedOptions.value[opt.id];
      if (opt.type === 'SINGLE' && selected) {
        const val = opt.values.find(v => v.id === selected);
        if (val) price += Number(val.additionalPrice || 0);
      } else if (opt.type === 'MULTIPLE' && Array.isArray(selected)) {
        selected.forEach(valId => {
          const val = opt.values.find(v => v.id === valId);
          if (val) price += Number(val.additionalPrice || 0);
        });
      }
    });
  }
  return price * quantity.value;
});

const handleAddToCart = () => {
  if (!selectedProduct.value) return;

  const choices = [];
  if (selectedProduct.value.options) {
    selectedProduct.value.options.forEach(opt => {
      const selected = selectedOptions.value[opt.id];
      if (opt.type === 'SINGLE' && selected) {
        const val = opt.values.find(v => v.id === selected);
        if (val) {
          choices.push({
            optionTitle: opt.title,
            valueName: val.name,
            price: val.additionalPrice,
            optionId: opt.id,
            valueId: val.id
          });
        }
      } else if (opt.type === 'MULTIPLE' && Array.isArray(selected)) {
        selected.forEach(valId => {
          const val = opt.values.find(v => v.id === valId);
          if (val) {
            choices.push({
              optionTitle: opt.title,
              valueName: val.name,
              price: val.additionalPrice,
              optionId: opt.id,
              valueId: val.id
            });
          }
        });
      }
    });
  }

  const baseProductPrice = Number(selectedProduct.value.price);
  const singleItemPrice = computedProductPrice.value / quantity.value;

  addToCart({
    id: selectedProduct.value.id,
    name: selectedProduct.value.name,
    basePrice: baseProductPrice,
    price: singleItemPrice, 
    totalPrice: computedProductPrice.value,
    quantity: quantity.value,
    choices: choices
  });

  productDrawerVisible.value = false;
};

const handleOrderNow = async () => {
  const activeSessionId = localStorage.getItem('active_session_id');
  if (!activeSessionId) {
    alert('Aktif masa oturumu bulunamadı. Lütfen masadaki QR kodu tekrar taratın.');
    return;
  }

  if (cart.value.length === 0) return;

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
    
    // Sepeti temizle
    clearCart();
    orderNote.value = '';
    cartDrawerVisible.value = false;

    // Sipariş takip ekranına yönlendir
    router.push(`/menu/${tenantId}/orders/${createdOrder.id}`);
  } catch (err) {
    console.error('Sipariş oluşturulamadı:', err);
    alert('Siparişiniz iletilemedi. Lütfen tekrar deneyin.');
  } finally {
    ordering.value = false;
  }
};

const cartCount = computed(() => cart.value.reduce((sum, item) => sum + item.quantity, 0));
</script>

<template>
  <div class="max-w-md mx-auto min-h-screen bg-[#F9FAFB] font-sans text-gray-900 pb-28 relative shadow-2xl">
    
    <header class="sticky top-0 bg-white/80 backdrop-blur-md z-40 px-5 py-5 flex justify-between items-center rounded-b-3xl shadow-[0_4px_30px_rgba(0,0,0,0.03)]">
      <div>
        <p class="text-sm text-gray-500 font-medium">Hoş Geldiniz</p>
        <h1 class="text-xl font-bold text-gray-900 tracking-tight">Menuly Restaurant</h1>
        <div class="flex items-center gap-1 text-[#991B1B] font-semibold text-sm mt-1">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path></svg>
          Masa {{ tableNo }}
        </div>
      </div>
      <button @click="router.push(`/menu/${tenantId}/orders`)" class="flex items-center gap-1.5 px-3.5 py-2.5 rounded-full bg-red-50 text-[#991B1B] hover:bg-red-100 transition-colors font-bold text-xs shadow-sm">
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01" />
        </svg>
        Siparişlerim
      </button>
    </header>

    <nav class="sticky top-[90px] z-30 py-3 bg-[#F9FAFB]/90 backdrop-blur-sm">
      <div class="flex overflow-x-auto gap-3 px-5 scrollbar-hide snap-x">
        <button
          v-for="cat in categories"
          :key="cat.id"
          :id="`nav-item-${cat.id}`"
          @click="scrollToCategory(cat.id)"
          class="snap-start flex-shrink-0 px-5 py-2.5 rounded-full text-sm font-semibold transition-all duration-300 flex items-center gap-2"
          :class="activeCategoryId === cat.id ? 'bg-[#991B1B] text-white shadow-lg shadow-red-800/30' : 'bg-white text-gray-600 border border-gray-100 shadow-sm'"
        >
          <span>{{ cat.name }}</span>
        </button>
      </div>
    </nav>

    <div class="px-5 mt-4">
      <div v-if="loading" class="flex flex-col items-center justify-center py-20 text-gray-400">
        <div class="w-10 h-10 border-4 border-red-100 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
        <p class="font-medium">Menü yükleniyor...</p>
      </div>

      <div v-else-if="error" class="text-center py-20 text-red-500 font-medium">
        <p>{{ error }}</p>
      </div>

      <div v-else>
        <section
          v-for="cat in categories"
          :key="cat.id"
          :id="`category-section-${cat.id}`"
          :data-category-id="cat.id"
          class="mb-8"
        >
          <h2 class="text-lg font-bold text-gray-900 mb-4 px-1">{{ cat.name }}</h2>
          <div class="grid grid-cols-2 gap-4">
            
            <div
              v-for="product in groupedProducts[cat.id]"
              :key="product.id"
              @click="openProductDetails(product)"
              class="bg-white rounded-[1.25rem] p-3 flex flex-col shadow-[0_4px_20px_rgba(0,0,0,0.04)] border border-gray-50 cursor-pointer transition-transform active:scale-95"
            >
              <div class="w-full aspect-square rounded-2xl overflow-hidden bg-gray-100 mb-3 relative">
                <img v-if="product.imageUrl" :src="product.imageUrl" class="w-full h-full object-cover" />
                <div v-else class="w-full h-full flex items-center justify-center text-4xl">🍔</div>
              </div>
              
              <div class="flex flex-col flex-1">
                <h3 class="text-[15px] font-bold text-gray-900 leading-tight mb-1">{{ product.name }}</h3>
                <p class="text-xs text-gray-400 line-clamp-2 mb-2">{{ product.description || 'Lezzetli ve taze malzemeler...' }}</p>
                
                <div class="mt-auto flex justify-between items-center">
                  <span class="text-[#991B1B] font-bold text-sm">₺{{ product.price }}</span>
                  <div class="w-6 h-6 rounded-full bg-[#991B1B] text-white flex items-center justify-center shadow-md shadow-red-800/40">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path></svg>
                  </div>
                </div>
              </div>
            </div>
            
            <div v-if="!groupedProducts[cat.id] || groupedProducts[cat.id].length === 0" class="col-span-2 text-center text-gray-400 text-sm py-4">
              Bu kategoride ürün bulunmuyor.
            </div>
          </div>
        </section>
      </div>
    </div>

    <!-- Sepet Alt Barı -->
    <div v-if="cartCount > 0" class="fixed bottom-6 left-1/2 -translate-x-1/2 w-[90%] max-w-[400px] z-50">
      <button @click="cartDrawerVisible = true" class="w-full bg-[#991B1B] text-white rounded-full p-4 flex items-center justify-between shadow-xl shadow-red-800/30 transition-transform active:scale-[0.98]">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 bg-white/20 rounded-full flex items-center justify-center font-bold text-sm">
            {{ cartCount }}
          </div>
          <span class="font-semibold">Sepeti Gör</span>
        </div>
        <span class="font-bold">₺{{ cartTotal }}</span>
      </button>
    </div>

    <!-- Ürün Detay Drawer'ı -->
    <BaseDrawer :visible="productDrawerVisible" @close="productDrawerVisible = false">
      <div v-if="selectedProduct" class="text-gray-900">
        <div class="flex justify-between items-center mb-2">
          <h2 class="text-xl font-bold">{{ selectedProduct.name }}</h2>
          <button @click="productDrawerVisible = false" class="w-8 h-8 flex items-center justify-center rounded-full bg-gray-100 text-gray-500">
            ✕
          </button>
        </div>
        
        <p class="text-sm text-gray-500 mb-6 leading-relaxed">{{ selectedProduct.description }}</p>

        <!-- Seçenekler Listesi -->
        <div v-if="selectedProduct.options && selectedProduct.options.length > 0" class="space-y-6 mb-8">
          <div v-for="opt in selectedProduct.options" :key="opt.id" class="border-t border-gray-100 pt-4">
            <div class="flex justify-between items-center mb-4">
              <h4 class="font-bold text-[15px]">{{ opt.title }}</h4>
              <span v-if="opt.isRequired" class="text-[10px] uppercase font-bold tracking-wider text-red-500 bg-red-50 px-2 py-1 rounded-md">Zorunlu</span>
            </div>

            <div class="space-y-3">
              <!-- Tekli Seçim -->
              <label v-if="opt.type === 'SINGLE'" v-for="val in opt.values" :key="val.id" class="flex items-center justify-between cursor-pointer group">
                <div class="flex items-center gap-3">
                  <input type="radio" :name="`option-${opt.id}`" :value="val.id" v-model="selectedOptions[opt.id]" class="w-5 h-5 text-[#991B1B] bg-gray-100 border-gray-300 focus:ring-[#991B1B]" />
                  <span class="text-sm font-medium text-gray-700 group-hover:text-gray-900">{{ val.name }}</span>
                </div>
                <span v-if="val.additionalPrice > 0" class="text-sm text-gray-500">+₺{{ val.additionalPrice }}</span>
              </label>

              <!-- Çoklu Seçim -->
              <label v-if="opt.type === 'MULTIPLE'" v-for="val in opt.values" :key="val.id" class="flex items-center justify-between cursor-pointer group">
                <div class="flex items-center gap-3">
                  <input type="checkbox" :value="val.id" v-model="selectedOptions[opt.id]" class="w-5 h-5 text-[#991B1B] bg-gray-100 border-gray-300 rounded focus:ring-[#991B1B]" />
                  <span class="text-sm font-medium text-gray-700 group-hover:text-gray-900">{{ val.name }}</span>
                </div>
                <span v-if="val.additionalPrice > 0" class="text-sm text-gray-500">+₺{{ val.additionalPrice }}</span>
              </label>
            </div>
          </div>
        </div>

        <div class="flex items-center gap-4 mt-8 pt-4 border-t border-gray-100">
          <div class="flex items-center bg-gray-50 rounded-full p-1 border border-gray-100">
            <button @click="quantity > 1 ? quantity-- : null" class="w-10 h-10 flex items-center justify-center rounded-full bg-white shadow-sm text-gray-600 font-medium">-</button>
            <span class="w-10 text-center font-bold">{{ quantity }}</span>
            <button @click="quantity++" class="w-10 h-10 flex items-center justify-center rounded-full bg-[#991B1B] shadow-sm text-white font-medium">+</button>
          </div>

          <button @click="handleAddToCart" class="flex-1 bg-[#991B1B] text-white py-4 rounded-full font-bold shadow-lg shadow-red-800/30 transition-transform active:scale-95">
            Ekle - ₺{{ computedProductPrice }}
          </button>
        </div>
      </div>
    </BaseDrawer>

    <!-- Sepet Detay Drawer'ı -->
    <BaseDrawer :visible="cartDrawerVisible" @close="cartDrawerVisible = false">
      <div class="text-gray-900 flex flex-col h-full">
        <div class="flex justify-between items-center mb-6">
          <button @click="cartDrawerVisible = false" class="w-10 h-10 flex items-center justify-center rounded-full bg-gray-50 text-gray-500 border border-gray-100">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path></svg>
          </button>
          <div class="text-center">
            <h2 class="text-lg font-bold">Sipariş Özeti</h2>
            <p class="text-xs text-[#991B1B] font-medium">Masa {{ tableNo }}</p>
          </div>
          <div class="w-10"></div> 
        </div>

        <div v-if="cart.length === 0" class="flex flex-col items-center justify-center py-20 text-gray-400">
          <svg class="w-16 h-16 mb-4 text-gray-200" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
          <p>Sepetiniz şu an boş.</p>
        </div>

        <div v-else class="flex-1 overflow-y-auto pb-24">
          <div class="space-y-4 mb-8">
            <div v-for="(item, index) in cart" :key="index" class="flex gap-4 items-center">
              <div class="flex-1">
                <h4 class="font-bold text-[15px] text-gray-900">{{ item.name }}</h4>
                <div v-if="item.choices.length > 0" class="text-xs text-gray-500 mt-1">
                  <span v-for="(choice, cIdx) in item.choices" :key="cIdx">
                    {{ choice.valueName }}<span v-if="cIdx < item.choices.length - 1">, </span>
                  </span>
                </div>
                <div class="text-[#991B1B] font-bold text-sm mt-1">₺{{ item.totalPrice }}</div>
              </div>
              
              <div class="flex items-center gap-3 bg-gray-50 rounded-full px-2 py-1 border border-gray-100">
                <button @click="updateQuantity(index, item.quantity - 1)" class="w-7 h-7 flex items-center justify-center rounded-full bg-white text-[#991B1B] font-bold shadow-sm">-</button>
                <span class="text-sm font-bold w-4 text-center">{{ item.quantity }}</span>
                <button @click="updateQuantity(index, item.quantity + 1)" class="w-7 h-7 flex items-center justify-center rounded-full bg-[#991B1B] text-white font-bold shadow-sm">+</button>
              </div>
            </div>
          </div>

          <!-- Sipariş Notu Ekleme -->
          <div class="mb-6">
            <h4 class="font-bold text-[15px] mb-3">Sipariş Notu</h4>
            <div class="flex items-center border border-gray-200 rounded-xl p-1 focus-within:border-[#991B1B] transition-colors">
              <input type="text" v-model="orderNote" placeholder="Mutfak için bir not yazın (örn: Acısız olsun)..." class="flex-1 bg-transparent px-3 py-2 text-sm outline-none" />
            </div>
          </div>

          <div class="space-y-3 border-t border-gray-100 pt-6">
            <div class="flex justify-between text-sm text-gray-500">
              <span>Ara Toplam</span>
              <span class="font-medium text-gray-900">₺{{ cartTotal }}</span>
            </div>
            <div class="flex justify-between text-lg font-bold pt-3 border-t border-gray-100">
              <span>Toplam Ödeme</span>
              <span class="text-[#991B1B]">₺{{ cartTotal }}</span>
            </div>
          </div>

          <div class="mt-8">
            <button 
              @click="handleOrderNow" 
              :disabled="ordering" 
              class="w-full bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white py-4 rounded-full font-bold text-lg shadow-xl shadow-red-800/30 transition-transform active:scale-95 flex items-center justify-center gap-2"
            >
              <span v-if="ordering" class="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
              {{ ordering ? 'Sipariş İletiliyor...' : 'Sipariş Ver' }}
            </button>
          </div>
        </div>
      </div>
    </BaseDrawer>
  </div>
</template>

<style>
.scrollbar-hide::-webkit-scrollbar {
    display: none;
}
.scrollbar-hide {
    -ms-overflow-style: none;
    scrollbar-width: none;
}
</style>