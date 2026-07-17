<script setup>
import { ref, onMounted, computed } from 'vue';
import catalogService from '../../../api/catalogService';
import tenantService from '../../../api/tenantService';
import { 
  Plus, 
  Trash2, 
  Edit3, 
  FileText, 
  Tag, 
  Package, 
  RefreshCw, 
  AlertCircle,
  CheckCircle,
  X,
  Eye,
  EyeOff,
  Settings,
  CreditCard,
  Lock
} from 'lucide-vue-next';

// Tab State
const activeTab = ref('categories'); // 'categories', 'products' or 'general'

// General States
const categories = ref([]);
const products = ref([]);
const loading = ref(false);
const error = ref(null);
const successMessage = ref('');

// Category Modal States
const isCategoryModalOpen = ref(false);
const categoryModalMode = ref('add'); // 'add' or 'edit'
const categoryForm = ref({
  id: null,
  name: '',
  displayOrder: 1
});
const categoryLoading = ref(false);
const categoryError = ref(null);

// Product Modal States
const isProductModalOpen = ref(false);
const productModalMode = ref('add'); // 'add' or 'edit'
const productForm = ref({
  id: null,
  categoryId: '',
  name: '',
  description: '',
  price: 0,
  imageUrl: '',
  isAvailable: true
});
const productLoading = ref(false);
const productError = ref(null);

// Tenant Settings State
const tenantInfo = ref({
  name: '',
  slug: '',
  paymentFlowType: 'CASH',
  settingsPassword: ''
});
const settingsLoading = ref(false);
const settingsError = ref(null);

// Filters
const selectedCategoryFilter = ref('');

// Natural sorting for categories
const sortedCategories = computed(() => {
  return [...categories.value].sort((a, b) => (a.displayOrder || 0) - (b.displayOrder || 0));
});

// Filtered products list
const filteredProducts = computed(() => {
  if (!selectedCategoryFilter.value) {
    return products.value;
  }
  return products.value.filter(p => p.categoryId === selectedCategoryFilter.value);
});

// Fetch Categories, Products & Settings
const fetchData = async () => {
  loading.value = true;
  error.value = null;
  try {
    const catRes = await catalogService.getCategories();
    categories.value = catRes.data;

    const prodRes = await catalogService.getProducts();
    products.value = prodRes.data;

    const settingsRes = await tenantService.getSettings();
    tenantInfo.value.name = settingsRes.data.name;
    tenantInfo.value.slug = settingsRes.data.slug;
    tenantInfo.value.paymentFlowType = settingsRes.data.paymentFlowType;

    // Set first category as default filter if not set
    if (categories.value.length > 0 && !selectedCategoryFilter.value) {
      selectedCategoryFilter.value = sortedCategories.value[0].id;
    }
  } catch (err) {
    console.error('Menü verileri çekilirken hata:', err);
    error.value = 'Katalog verileri yüklenirken bir hata oluştu.';
  } finally {
    loading.value = false;
  }
};

// Save Tenant Settings
const handleSaveSettings = async () => {
  settingsLoading.value = true;
  settingsError.value = null;

  try {
    const payload = {
      paymentFlowType: tenantInfo.value.paymentFlowType,
      settingsPassword: tenantInfo.value.settingsPassword.trim() || null
    };
    
    await tenantService.updateSettings(payload);
    showSuccess('Genel ayarlar başarıyla güncellendi.');
    tenantInfo.value.settingsPassword = ''; // Clear password field after successful update
  } catch (err) {
    console.error('Ayarlar kaydedilirken hata:', err);
    settingsError.value = 'Genel ayarlar güncellenemedi. Lütfen tekrar deneyin.';
  } finally {
    settingsLoading.value = false;
  }
};

// Open Category Modal
const openCategoryModal = (mode, category = null) => {
  categoryModalMode.value = mode;
  categoryError.value = null;
  if (mode === 'edit' && category) {
    categoryForm.value = {
      id: category.id,
      name: category.name,
      displayOrder: category.displayOrder
    };
  } else {
    categoryForm.value = {
      id: null,
      name: '',
      displayOrder: categories.value.length + 1
    };
  }
  isCategoryModalOpen.value = true;
};

// Save Category
const handleSaveCategory = async () => {
  if (!categoryForm.value.name.trim()) {
    categoryError.value = 'Kategori adı boş bırakılamaz.';
    return;
  }

  categoryLoading.value = true;
  categoryError.value = null;

  try {
    const data = {
      name: categoryForm.value.name.trim(),
      displayOrder: parseInt(categoryForm.value.displayOrder) || 1
    };

    if (categoryModalMode.value === 'add') {
      const response = await catalogService.createCategory(data);
      categories.value.push(response.data);
      showSuccess(`Kategori "${data.name}" başarıyla oluşturuldu.`);
    } else {
      const response = await catalogService.updateCategory(categoryForm.value.id, data);
      const index = categories.value.findIndex(c => c.id === categoryForm.value.id);
      if (index !== -1) {
        categories.value[index] = response.data;
      }
      showSuccess(`Kategori "${data.name}" güncellendi.`);
    }
    isCategoryModalOpen.value = false;
  } catch (err) {
    console.error('Kategori kaydedilirken hata:', err);
    categoryError.value = 'Kategori kaydedilemedi. Lütfen tekrar deneyin.';
  } finally {
    categoryLoading.value = false;
  }
};

// Delete Category
const handleDeleteCategory = async (category) => {
  const hasProducts = products.value.some(p => p.categoryId === category.id);
  if (hasProducts) {
    alert(`"${category.name}" kategorisinde ürünler bulunmaktadır. Kategoriyi silmeden önce lütfen bağlı ürünleri silin veya başka bir kategoriye taşıyın.`);
    return;
  }

  if (!confirm(`"${category.name}" kategorisini silmek istediğinize emin misiniz?`)) {
    return;
  }

  try {
    await catalogService.deleteCategory(category.id);
    categories.value = categories.value.filter(c => c.id !== category.id);
    showSuccess(`Kategori "${category.name}" silindi.`);
    if (selectedCategoryFilter.value === category.id) {
      selectedCategoryFilter.value = categories.value.length > 0 ? sortedCategories.value[0].id : '';
    }
  } catch (err) {
    console.error('Kategori silinirken hata:', err);
    alert('Kategori silinemedi. Lütfen tekrar deneyin.');
  }
};

// Open Product Modal
const openProductModal = (mode, product = null) => {
  productModalMode.value = mode;
  productError.value = null;
  
  if (mode === 'edit' && product) {
    productForm.value = {
      id: product.id,
      categoryId: product.categoryId,
      name: product.name,
      description: product.description || '',
      price: product.price,
      imageUrl: product.imageUrl || '',
      isAvailable: product.isAvailable
    };
  } else {
    productForm.value = {
      id: null,
      categoryId: selectedCategoryFilter.value || (categories.value.length > 0 ? sortedCategories.value[0].id : ''),
      name: '',
      description: '',
      price: 0,
      imageUrl: '',
      isAvailable: true
    };
  }
  isProductModalOpen.value = true;
};

// Save Product
const handleSaveProduct = async () => {
  if (!productForm.value.name.trim()) {
    productError.value = 'Ürün adı boş bırakılamaz.';
    return;
  }
  if (!productForm.value.categoryId) {
    productError.value = 'Lütfen bir kategori seçin.';
    return;
  }
  if (productForm.value.price <= 0) {
    productError.value = 'Ürün fiyatı 0\'dan büyük olmalıdır.';
    return;
  }

  productLoading.value = true;
  productError.value = null;

  try {
    const data = {
      categoryId: productForm.value.categoryId,
      name: productForm.value.name.trim(),
      description: productForm.value.description.trim(),
      price: Number(productForm.value.price),
      imageUrl: productForm.value.imageUrl.trim() || null,
      isAvailable: productForm.value.isAvailable
    };

    if (productModalMode.value === 'add') {
      const response = await catalogService.createProduct(data);
      products.value.push(response.data);
      showSuccess(`Ürün "${data.name}" başarıyla eklendi.`);
    } else {
      const response = await catalogService.updateProduct(productForm.value.id, data);
      const index = products.value.findIndex(p => p.id === productForm.value.id);
      if (index !== -1) {
        products.value[index] = response.data;
      }
      showSuccess(`Ürün "${data.name}" güncellendi.`);
    }
    isProductModalOpen.value = false;
  } catch (err) {
    console.error('Ürün kaydedilirken hata:', err);
    productError.value = 'Ürün kaydedilemedi. Lütfen tüm alanları doğru doldurduğunuzdan emin olun.';
  } finally {
    productLoading.value = false;
  }
};

// Toggle Availability Quick Action
const toggleAvailability = async (product) => {
  try {
    const data = {
      categoryId: product.categoryId,
      name: product.name,
      description: product.description || '',
      price: product.price,
      imageUrl: product.imageUrl || null,
      isAvailable: !product.isAvailable
    };

    const response = await catalogService.updateProduct(product.id, data);
    const index = products.value.findIndex(p => p.id === product.id);
    if (index !== -1) {
      products.value[index] = response.data;
    }
    showSuccess(`"${product.name}" satış durumu güncellendi.`);
  } catch (err) {
    console.error('Aktiflik güncellenirken hata:', err);
    alert('Aktiflik durumu değiştirilemedi.');
  }
};

// Delete Product
const handleDeleteProduct = async (product) => {
  if (!confirm(`"${product.name}" ürününü silmek istediğinize emin misiniz?`)) {
    return;
  }

  try {
    await catalogService.deleteProduct(product.id);
    products.value = products.value.filter(p => p.id !== product.id);
    showSuccess(`Ürün "${product.name}" silindi.`);
  } catch (err) {
    console.error('Ürün silinirken hata:', err);
    alert('Ürün silinemedi. Lütfen tekrar deneyin.');
  }
};

// Success notification helper
const showSuccess = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = '';
  }, 4000);
};

// Format currency
const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

onMounted(() => {
  fetchData();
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
    <div class="bg-white rounded-3xl border border-slate-200/80 p-6 flex flex-col md:flex-row items-center justify-between gap-4 shadow-sm">
      <div class="flex items-center gap-3">
        <div class="p-3 bg-slate-900 text-white rounded-2xl shadow-md">
          <Tag v-if="activeTab === 'categories'" class="w-5 h-5" />
          <Package v-else-if="activeTab === 'products'" class="w-5 h-5" />
          <Settings v-else class="w-5 h-5" />
        </div>
        <div>
          <h1 class="text-xl font-black text-slate-900">Menü & Genel Ayarlar</h1>
          <p class="text-xs text-slate-400 font-medium mt-1">Kategorileri, ürünleri ve restorana özel şifre/ödeme ayarlarını düzenleyin.</p>
        </div>
      </div>

      <!-- Tab Switcher & Actions -->
      <div class="flex items-center gap-2 w-full md:w-auto">
        <div class="bg-slate-100 p-1.5 rounded-2xl flex items-center gap-1 w-full md:w-auto overflow-x-auto no-scrollbar">
          <button 
            @click="activeTab = 'categories'"
            class="flex-1 md:flex-none px-4 py-2 rounded-xl text-xs font-bold transition-all cursor-pointer whitespace-nowrap"
            :class="activeTab === 'categories' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-900'"
          >
            Kategoriler
          </button>
          
          <button 
            @click="activeTab = 'products'"
            class="flex-1 md:flex-none px-4 py-2 rounded-xl text-xs font-bold transition-all cursor-pointer whitespace-nowrap"
            :class="activeTab === 'products' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-900'"
          >
            Ürünler
          </button>

          <button 
            @click="activeTab = 'general'"
            class="flex-1 md:flex-none px-4 py-2 rounded-xl text-xs font-bold transition-all cursor-pointer whitespace-nowrap"
            :class="activeTab === 'general' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-900'"
          >
            Genel Ayarlar
          </button>
        </div>

        <button 
          @click="fetchData"
          class="p-2.5 bg-slate-100 hover:bg-slate-200 rounded-xl text-slate-600 transition-colors cursor-pointer active:scale-95 flex items-center justify-center shrink-0"
          title="Yenile"
        >
          <RefreshCw :class="['w-4 h-4', loading ? 'animate-spin' : '']" />
        </button>
      </div>
    </div>

    <!-- Error/Loading states -->
    <div v-if="error" class="bg-red-50 text-[#991B1B] border border-red-100 rounded-3xl p-6 text-center shadow-sm">
      <AlertCircle class="w-10 h-10 mx-auto mb-3 text-red-500" />
      <h3 class="font-extrabold text-base mb-1">Hata Oluştu</h3>
      <p class="text-xs font-medium">{{ error }}</p>
      <button @click="fetchData" class="mt-4 px-4 py-2 bg-[#991B1B] hover:bg-[#7F1D1D] text-white font-bold text-xs rounded-xl">Tekrar Dene</button>
    </div>

    <div v-else-if="loading && categories.length === 0" class="flex flex-col items-center justify-center py-20 bg-white rounded-3xl border border-slate-200/80 shadow-sm">
      <div class="w-10 h-10 border-3 border-slate-200 border-t-[#991B1B] rounded-full animate-spin mb-4"></div>
      <p class="text-slate-500 font-semibold text-sm tracking-wide">Veriler yükleniyor...</p>
    </div>

    <div v-else>
      <!-- ========================================== -->
      <!-- TAB 1: CATEGORIES SECTION                  -->
      <!-- ========================================== -->
      <section v-if="activeTab === 'categories'" class="space-y-4">
        <div class="flex items-center justify-between">
          <h2 class="text-sm font-bold text-slate-400 uppercase tracking-wider">Kategori Listesi</h2>
          <button 
            @click="openCategoryModal('add')"
            class="flex items-center gap-2 px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white font-extrabold text-xs rounded-xl shadow-sm cursor-pointer"
          >
            <Plus class="w-4 h-4" />
            <span>Kategori Ekle</span>
          </button>
        </div>

        <div class="bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden">
          <div class="divide-y divide-slate-100">
            <div 
              v-for="category in sortedCategories" 
              :key="category.id"
              class="px-6 py-4 flex items-center justify-between hover:bg-slate-50/50 transition-colors"
            >
              <div class="flex items-center gap-4">
                <!-- Order Badge -->
                <span class="w-7 h-7 bg-slate-100 rounded-lg flex items-center justify-center text-xs font-black text-slate-500">
                  {{ category.displayOrder }}
                </span>
                <div>
                  <h3 class="text-sm font-extrabold text-slate-950">{{ category.name }}</h3>
                  <p class="text-[10px] text-slate-400 font-bold uppercase tracking-wider">
                    {{ products.filter(p => p.categoryId === category.id).length }} Ürün
                  </p>
                </div>
              </div>

              <!-- Actions -->
              <div class="flex items-center gap-2">
                <button 
                  @click="openCategoryModal('edit', category)"
                  class="p-2 text-slate-400 hover:text-slate-900 hover:bg-slate-100 rounded-xl transition-all cursor-pointer"
                  title="Düzenle"
                >
                  <Edit3 class="w-4 h-4" />
                </button>
                <button 
                  @click="handleDeleteCategory(category)"
                  class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition-all cursor-pointer"
                  title="Sil"
                >
                  <Trash2 class="w-4 h-4" />
                </button>
              </div>
            </div>

            <div v-if="categories.length === 0" class="py-12 text-center text-slate-400 font-medium text-xs">
              Kategori bulunmuyor. Yeni bir kategori ekleyerek başlayın.
            </div>
          </div>
        </div>
      </section>

      <!-- ========================================== -->
      <!-- TAB 2: PRODUCTS SECTION                    -->
      <!-- ========================================== -->
      <section v-else-if="activeTab === 'products'" class="space-y-4">
        <!-- Filter and Create bar -->
        <div class="flex flex-col sm:flex-row items-center justify-between gap-4">
          <!-- Category Filter Dropdown -->
          <div class="flex items-center gap-2 w-full sm:w-auto">
            <span class="text-xs font-bold text-slate-400 uppercase tracking-wider shrink-0">Kategori:</span>
            <select 
              v-model="selectedCategoryFilter"
              class="flex-1 sm:flex-initial pl-3 pr-8 py-2 bg-white border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-slate-900 cursor-pointer appearance-none min-w-[150px]"
            >
              <option v-for="cat in sortedCategories" :key="cat.id" :value="cat.id">
                {{ cat.name }}
              </option>
            </select>
          </div>

          <button 
            @click="openProductModal('add')"
            class="w-full sm:w-auto flex items-center justify-center gap-2 px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white font-extrabold text-xs rounded-xl shadow-sm cursor-pointer"
            :disabled="categories.length === 0"
          >
            <Plus class="w-4 h-4" />
            <span>Ürün Ekle</span>
          </button>
        </div>

        <!-- Products List -->
        <div v-if="filteredProducts.length === 0" class="text-center py-16 bg-white rounded-3xl border border-slate-200/80 shadow-sm border-dashed">
          <Package class="w-10 h-10 text-slate-300 mx-auto mb-3" />
          <p class="text-slate-400 text-xs font-semibold">Bu kategoride henüz ürün bulunmuyor.</p>
        </div>

        <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div 
            v-for="product in filteredProducts" 
            :key="product.id"
            class="bg-white border border-slate-200/70 hover:border-slate-300 rounded-3xl p-4 shadow-sm flex gap-4 transition-all duration-200"
            :class="!product.isAvailable ? 'opacity-65' : ''"
          >
            <!-- Product Image -->
            <div class="w-20 h-20 bg-slate-50 border border-slate-100 rounded-2xl overflow-hidden shrink-0 flex items-center justify-center relative">
              <img 
                v-if="product.imageUrl" 
                :src="product.imageUrl" 
                :alt="product.name"
                class="w-full h-full object-cover"
                @error="(e) => e.target.style.display = 'none'"
              />
              <FileText v-else class="w-6 h-6 text-slate-300" />
            </div>

            <!-- Product Details -->
            <div class="flex-1 min-w-0 flex flex-col justify-between">
              <div>
                <div class="flex items-start justify-between gap-2">
                  <h3 class="text-sm font-extrabold text-slate-950 truncate">{{ product.name }}</h3>
                  <span class="text-xs font-black text-slate-900 shrink-0">{{ formatCurrency(product.price) }}</span>
                </div>
                <p class="text-[11px] text-slate-400 font-medium line-clamp-2 mt-1">{{ product.description || 'Açıklama girilmemiş.' }}</p>
              </div>

              <!-- Action Toolbar -->
              <div class="flex items-center justify-between border-t border-slate-100 pt-2.5 mt-2">
                <!-- Status Badge/Toggle -->
                <button 
                  @click="toggleAvailability(product)"
                  class="flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[10px] font-bold border transition-colors cursor-pointer"
                  :class="product.isAvailable ? 'bg-emerald-50 text-emerald-700 border-emerald-100 hover:bg-emerald-100' : 'bg-rose-50 text-rose-700 border-rose-100 hover:bg-rose-100'"
                >
                  <Eye v-if="product.isAvailable" class="w-3.5 h-3.5" />
                  <EyeOff v-else class="w-3.5 h-3.5" />
                  <span>{{ product.isAvailable ? 'Satışta' : 'Tükendi' }}</span>
                </button>

                <!-- Edit / Delete -->
                <div class="flex items-center gap-1">
                  <button 
                    @click="openProductModal('edit', product)"
                    class="p-1.5 text-slate-400 hover:text-slate-900 hover:bg-slate-100 rounded-lg transition-colors cursor-pointer"
                    title="Düzenle"
                  >
                    <Edit3 class="w-4 h-4" />
                  </button>
                  <button 
                    @click="handleDeleteProduct(product)"
                    class="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors cursor-pointer"
                    title="Sil"
                  >
                    <Trash2 class="w-4 h-4" />
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ========================================== -->
      <!-- TAB 3: GENERAL SETTINGS SECTION            -->
      <!-- ========================================== -->
      <section v-else class="space-y-4 max-w-2xl mx-auto">
        <h2 class="text-sm font-bold text-slate-400 uppercase tracking-wider mb-2">Genel Restoran Ayarları</h2>

        <div class="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-6">
          <div v-if="settingsError" class="bg-rose-50 text-[#991B1B] border border-rose-100 rounded-2xl p-4 text-xs font-semibold flex items-center gap-2">
            <AlertCircle class="w-4 h-4 shrink-0 text-rose-600" />
            <p>{{ settingsError }}</p>
          </div>

          <form @submit.prevent="handleSaveSettings" class="space-y-5">
            <!-- Restaurant Info (Read-only representation) -->
            <div class="grid grid-cols-2 gap-4 bg-slate-50 rounded-2xl p-4 border border-slate-100">
              <div>
                <span class="block text-[9px] font-black text-slate-400 uppercase tracking-wider mb-0.5">Restoran Adı</span>
                <span class="text-xs font-bold text-slate-700">{{ tenantInfo.name }}</span>
              </div>
              <div>
                <span class="block text-[9px] font-black text-slate-400 uppercase tracking-wider mb-0.5">Slug Adresi</span>
                <span class="text-xs font-mono font-bold text-[#991B1B]">{{ tenantInfo.slug }}</span>
              </div>
            </div>

            <!-- Payment Flow Type -->
            <div>
              <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <CreditCard class="w-4 h-4 text-slate-400" />
                Ödeme Yöntemi Modu
              </label>
              <select 
                v-model="tenantInfo.paymentFlowType"
                class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white cursor-pointer"
                required
                :disabled="settingsLoading"
              >
                <option value="CASH">Nakit Ödeme (CASH)</option>
                <option value="PRE_PAYMENT">Ön Ödemeli Sipariş (PRE_PAYMENT)</option>
                <option value="POST_PAYMENT">Sipariş Sonrası Kasada Ödeme (POST_PAYMENT)</option>
              </select>
              <p class="text-[10px] text-slate-400 font-medium mt-1.5 pl-1">
                Restoranınızın sipariş oluşturulurken veya hesap kapatılırken uygulayacağı temel finansal akışı belirler.
              </p>
            </div>

            <!-- Settings Password/PIN -->
            <div>
              <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <Lock class="w-4 h-4 text-slate-400" />
                Yönetici Giriş Şifresi (Sudo PIN)
              </label>
              <input 
                type="password" 
                v-model="tenantInfo.settingsPassword" 
                placeholder="Yeni bir yönetici şifresi girin (Boş bırakılırsa değişmez)"
                class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
                :disabled="settingsLoading"
                autocomplete="new-password"
              />
              <p class="text-[10px] text-slate-400 font-medium mt-1.5 pl-1">
                Ayarlar sekmesine girmek için personelden istenecek yönetici onay şifresini günceller (Varsayılan: 1234).
              </p>
            </div>

            <!-- Submit -->
            <button 
              type="submit" 
              :disabled="settingsLoading" 
              class="w-full py-3 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-xl text-xs shadow-md shadow-red-950/10 transition-all duration-200 flex items-center justify-center gap-2 cursor-pointer"
            >
              <span v-if="settingsLoading" class="w-3.5 h-3.5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
              {{ settingsLoading ? 'Kaydediliyor...' : 'Değişiklikleri Kaydet' }}
            </button>
          </form>
        </div>
      </section>
    </div>

    <!-- ========================================== -->
    <!-- CATEGORY CREATION/EDITION MODAL            -->
    <!-- ========================================== -->
    <div v-if="isCategoryModalOpen" class="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div @click="isCategoryModalOpen = false" class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm"></div>
      
      <div class="relative w-full max-w-sm bg-white rounded-3xl border border-slate-100 shadow-2xl p-6 animate-scale-in">
        <button @click="isCategoryModalOpen = false" class="absolute top-5 right-5 p-1.5 hover:bg-slate-100 rounded-lg text-slate-400 transition-colors cursor-pointer">
          <X class="w-4.5 h-4.5" />
        </button>

        <h3 class="text-base font-extrabold text-slate-900 mb-4">
          {{ categoryModalMode === 'add' ? 'Yeni Kategori Ekle' : 'Kategoriyi Düzenle' }}
        </h3>

        <div v-if="categoryError" class="mb-4 bg-rose-50 text-[#991B1B] border border-rose-100 rounded-xl p-3 text-xs font-semibold flex items-center gap-2">
          <AlertCircle class="w-4 h-4 shrink-0 text-rose-600" />
          <p>{{ categoryError }}</p>
        </div>

        <form @submit.prevent="handleSaveCategory" class="space-y-4">
          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">KATEGORİ ADI</label>
            <input 
              type="text" 
              v-model="categoryForm.name" 
              placeholder="Örn: Kebaplar, İçecekler, Tatlılar" 
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
              required
              :disabled="categoryLoading"
            />
          </div>

          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">GÖRÜNTÜLEME SIRASI (DISPLAY ORDER)</label>
            <input 
              type="number" 
              v-model="categoryForm.displayOrder" 
              min="1"
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
              required
              :disabled="categoryLoading"
            />
          </div>

          <button 
            type="submit" 
            :disabled="categoryLoading"
            class="w-full py-2.5 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-xl text-xs shadow-md shadow-red-950/10 transition-all cursor-pointer flex items-center justify-center gap-2"
          >
            <span v-if="categoryLoading" class="w-3.5 h-3.5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
            {{ categoryLoading ? 'Kaydediliyor...' : 'Kategoriyi Kaydet' }}
          </button>
        </form>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- PRODUCT CREATION/EDITION MODAL             -->
    <!-- ========================================== -->
    <div v-if="isProductModalOpen" class="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div @click="isProductModalOpen = false" class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm"></div>
      
      <div class="relative w-full max-w-md bg-white rounded-3xl border border-slate-100 shadow-2xl p-6 animate-scale-in max-h-[90vh] overflow-y-auto">
        <button @click="isProductModalOpen = false" class="absolute top-5 right-5 p-1.5 hover:bg-slate-100 rounded-lg text-slate-400 transition-colors cursor-pointer">
          <X class="w-4.5 h-4.5" />
        </button>

        <h3 class="text-base font-extrabold text-slate-900 mb-4">
          {{ productModalMode === 'add' ? 'Yeni Ürün Ekle' : 'Ürünü Düzenle' }}
        </h3>

        <div v-if="productError" class="mb-4 bg-rose-50 text-[#991B1B] border border-rose-100 rounded-xl p-3 text-xs font-semibold flex items-center gap-2">
          <AlertCircle class="w-4 h-4 shrink-0 text-rose-600" />
          <p>{{ productError }}</p>
        </div>

        <form @submit.prevent="handleSaveProduct" class="space-y-4">
          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">KATEGORİ</label>
            <select 
              v-model="productForm.categoryId"
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white cursor-pointer"
              required
              :disabled="productLoading"
            >
              <option v-for="cat in sortedCategories" :key="cat.id" :value="cat.id">
                {{ cat.name }}
              </option>
            </select>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div class="col-span-2 sm:col-span-1">
              <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">ÜRÜN ADI</label>
              <input 
                type="text" 
                v-model="productForm.name" 
                placeholder="Örn: Adana Kebap" 
                class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
                required
                :disabled="productLoading"
              />
            </div>
            
            <div class="col-span-2 sm:col-span-1">
              <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">FİYAT (TL)</label>
              <input 
                type="number" 
                step="0.01" 
                v-model="productForm.price" 
                placeholder="Örn: 240" 
                class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
                required
                :disabled="productLoading"
              />
            </div>
          </div>

          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">RESİM URL (OPSİYONEL)</label>
            <input 
              type="url" 
              v-model="productForm.imageUrl" 
              placeholder="https://example.com/resim.jpg" 
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200"
              :disabled="productLoading"
            />
            <!-- URL Preview -->
            <div v-if="productForm.imageUrl" class="mt-2 w-16 h-16 rounded-xl border border-slate-100 overflow-hidden bg-slate-50 flex items-center justify-center">
              <img :src="productForm.imageUrl" class="w-full h-full object-cover" @error="(e) => e.target.style.display='none'" />
            </div>
          </div>

          <div>
            <label class="block text-[9px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">AÇIKLAMA</label>
            <textarea 
              v-model="productForm.description" 
              placeholder="İçindekiler, servis şekli vb. bilgileri yazın..." 
              rows="3"
              class="w-full px-4.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-[#991B1B] focus:bg-white transition-all duration-200 resize-none"
              :disabled="productLoading"
            ></textarea>
          </div>

          <div class="flex items-center gap-3">
            <input 
              type="checkbox" 
              id="isAvailable" 
              v-model="productForm.isAvailable" 
              class="w-4 h-4 accent-[#991B1B] rounded cursor-pointer"
              :disabled="productLoading"
            />
            <label for="isAvailable" class="text-xs font-bold text-slate-700 cursor-pointer select-none">
              Ürün hemen satışa sunulsun (Mevcut)
            </label>
          </div>

          <button 
            type="submit" 
            :disabled="productLoading"
            class="w-full py-2.5 bg-[#991B1B] hover:bg-[#7F1D1D] disabled:opacity-50 text-white font-extrabold rounded-xl text-xs shadow-md shadow-red-950/10 transition-all cursor-pointer flex items-center justify-center gap-2"
          >
            <span v-if="productLoading" class="w-3.5 h-3.5 border-2 border-white/20 border-t-white rounded-full animate-spin"></span>
            {{ productLoading ? 'Kaydediliyor...' : 'Ürünü Kaydet' }}
          </button>
        </form>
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

/* Remove scrollbar for tab container */
.no-scrollbar::-webkit-scrollbar {
  display: none;
}
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
