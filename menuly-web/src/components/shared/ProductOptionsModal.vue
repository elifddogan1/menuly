<script setup>
import { ref, computed, watch } from 'vue';
import BaseDrawer from '../base/BaseDrawer.vue';
import BaseModal from '../base/BaseModal.vue';
import { X, Minus, Plus, Check } from 'lucide-vue-next';

const props = defineProps({
  visible: Boolean,
  product: Object,
  layout: {
    type: String,
    default: 'drawer' // 'drawer' or 'modal'
  }
});

const emit = defineEmits(['close', 'confirm']);

const selectedOptions = ref({});
const quantity = ref(1);

watch(() => props.product, (newProduct) => {
  if (!newProduct) return;
  quantity.value = 1;
  const initialOptions = {};
  if (newProduct.options) {
    newProduct.options.forEach(opt => {
      if (opt.type === 'SINGLE' && opt.values && opt.values.length > 0) {
        initialOptions[opt.id] = opt.values[0].id;
      } else if (opt.type === 'MULTIPLE') {
        initialOptions[opt.id] = [];
      }
    });
  }
  selectedOptions.value = initialOptions;
}, { immediate: true });

const computedProductPrice = computed(() => {
  if (!props.product) return 0;
  let price = Number(props.product.price);
  if (props.product.options) {
    props.product.options.forEach(opt => {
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

const formatCurrency = (val) => {
  return new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(val);
};

const handleConfirm = () => {
  if (!props.product) return;

  // Zorunlu alan kontrolü
  if (props.product.options) {
    for (const opt of props.product.options) {
      const selected = selectedOptions.value[opt.id];
      const isRequired = opt.required || opt.isRequired;
      if (isRequired) {
        if (opt.type === 'SINGLE' && !selected) {
          alert(`Lütfen "${opt.title}" için bir seçim yapın.`);
          return;
        }
        if (opt.type === 'MULTIPLE' && (!Array.isArray(selected) || selected.length === 0)) {
          alert(`Lütfen "${opt.title}" için en az bir seçim yapın.`);
          return;
        }
      }
    }
  }

  const choices = [];
  if (props.product.options) {
    props.product.options.forEach(opt => {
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

  const baseProductPrice = Number(props.product.price);
  const singleItemPrice = computedProductPrice.value / quantity.value;

  emit('confirm', {
    id: props.product.id,
    name: props.product.name,
    basePrice: baseProductPrice,
    price: singleItemPrice,
    singleItemPrice: singleItemPrice,
    totalPrice: computedProductPrice.value,
    quantity: quantity.value,
    choices: choices
  });
};
</script>

<template>
  <component 
    :is="layout === 'modal' ? BaseModal : BaseDrawer" 
    :visible="visible" 
    @close="$emit('close')"
  >
    <div v-if="product" class="text-slate-900 flex flex-col h-full max-h-[85vh]">
      
      <!-- Üst Başlık (Header) -->
      <div class="flex justify-between items-start mb-5 pb-4 border-b border-slate-100">
        <div class="pr-4">
          <h3 class="text-xl font-black text-slate-900 leading-tight tracking-tight">{{ product.name }}</h3>
          <span class="text-sm font-bold text-slate-500 mt-1 block">{{ formatCurrency(product.price) }}</span>
        </div>
        <button @click="$emit('close')" class="w-9 h-9 shrink-0 flex items-center justify-center rounded-full bg-slate-100 text-slate-500 hover:bg-slate-200 hover:text-slate-900 transition-colors cursor-pointer active:scale-95">
          <X class="w-5 h-5" />
        </button>
      </div>

      <!-- Seçenekler Alanı (Scrollable) -->
      <div class="flex-1 overflow-y-auto scrollbar-hide px-1 pb-4">
        <div v-for="opt in product.options" :key="opt.id" class="mb-8 last:mb-0">
          
          <!-- Seçenek Grubu Başlığı -->
          <div class="flex justify-between items-center mb-3">
            <span class="text-sm font-black text-slate-800 tracking-wide">
              {{ opt.title }}
            </span>
            <span v-if="opt.required || opt.isRequired" class="text-[10px] bg-slate-100 text-slate-600 font-bold uppercase tracking-wider px-2.5 py-1 rounded-md">
              Zorunlu
            </span>
            <span v-else class="text-[10px] text-slate-400 font-bold uppercase tracking-wider">
              İsteğe Bağlı
            </span>
          </div>

          <!-- Tekli Seçim (Radyo Buton Mantığı) -->
          <div v-if="opt.type === 'SINGLE'" class="space-y-2.5">
            <label 
              v-for="val in opt.values" 
              :key="val.id"
              class="flex items-center justify-between p-4 rounded-2xl border-2 transition-all cursor-pointer group"
              :class="selectedOptions[opt.id] === val.id ? 'border-slate-900 bg-slate-50 shadow-sm' : 'border-slate-100 bg-white hover:border-slate-300'"
            >
              <div class="flex items-center gap-3.5 flex-1 min-w-0">
                <input type="radio" :name="opt.id" v-model="selectedOptions[opt.id]" :value="val.id" class="hidden" />
                <!-- Özel Radyo İkonu -->
                <div class="w-5 h-5 shrink-0 rounded-full border-2 flex items-center justify-center transition-colors"
                     :class="selectedOptions[opt.id] === val.id ? 'border-slate-900' : 'border-slate-300 group-hover:border-slate-400'">
                  <div v-if="selectedOptions[opt.id] === val.id" class="w-2.5 h-2.5 bg-slate-900 rounded-full animate-fade-in"></div>
                </div>
                <span class="text-sm font-bold truncate transition-colors" :class="selectedOptions[opt.id] === val.id ? 'text-slate-900' : 'text-slate-600'">
                  {{ val.name }}
                </span>
              </div>
              <span v-if="val.additionalPrice > 0" class="shrink-0 text-sm font-black transition-colors" :class="selectedOptions[opt.id] === val.id ? 'text-slate-900' : 'text-slate-400'">
                +{{ formatCurrency(val.additionalPrice) }}
              </span>
            </label>
          </div>

          <!-- Çoklu Seçim (Checkbox Mantığı) -->
          <div v-else-if="opt.type === 'MULTIPLE'" class="space-y-2.5">
            <label 
              v-for="val in opt.values" 
              :key="val.id"
              class="flex items-center justify-between p-4 rounded-2xl border-2 transition-all cursor-pointer group"
              :class="selectedOptions[opt.id]?.includes(val.id) ? 'border-slate-900 bg-slate-50 shadow-sm' : 'border-slate-100 bg-white hover:border-slate-300'"
            >
              <div class="flex items-center gap-3.5 flex-1 min-w-0">
                <input type="checkbox" v-model="selectedOptions[opt.id]" :value="val.id" class="hidden" />
                <!-- Özel Checkbox İkonu -->
                <div class="w-5 h-5 shrink-0 rounded-md border-2 flex items-center justify-center transition-colors"
                     :class="selectedOptions[opt.id]?.includes(val.id) ? 'border-slate-900 bg-slate-900' : 'border-slate-300 group-hover:border-slate-400'">
                  <Check v-if="selectedOptions[opt.id]?.includes(val.id)" class="w-3.5 h-3.5 text-white animate-fade-in" />
                </div>
                <span class="text-sm font-bold truncate transition-colors" :class="selectedOptions[opt.id]?.includes(val.id) ? 'text-slate-900' : 'text-slate-600'">
                  {{ val.name }}
                </span>
              </div>
              <span v-if="val.additionalPrice > 0" class="shrink-0 text-sm font-black transition-colors" :class="selectedOptions[opt.id]?.includes(val.id) ? 'text-slate-900' : 'text-slate-400'">
                +{{ formatCurrency(val.additionalPrice) }}
              </span>
            </label>
          </div>

        </div>
      </div>

      <!-- Alt Bar (Miktar ve Ekleme Butonu) -->
      <div class="pt-5 border-t border-slate-100 mt-2 flex items-center gap-3 sm:gap-4 bg-white z-10">
        
        <!-- Miktar Ayarlayıcı -->
        <div class="flex items-center justify-between border-2 border-slate-100 rounded-2xl p-1 bg-slate-50 w-[120px] shrink-0">
          <button 
            @click="quantity = Math.max(1, quantity - 1)" 
            class="w-10 h-10 flex items-center justify-center rounded-xl bg-white text-slate-700 shadow-sm font-bold active:scale-95 transition-transform cursor-pointer"
          >
            <Minus class="w-4 h-4" />
          </button>
          <span class="text-sm font-black text-slate-900">{{ quantity }}</span>
          <button 
            @click="quantity++" 
            class="w-10 h-10 flex items-center justify-center rounded-xl bg-slate-900 text-white shadow-sm font-bold active:scale-95 transition-transform cursor-pointer"
          >
            <Plus class="w-4 h-4" />
          </button>
        </div>

        <!-- Sepete Ekle Butonu -->
        <button 
          @click="handleConfirm"
          class="flex-1 bg-slate-900 hover:bg-slate-800 text-white py-4 rounded-2xl font-bold text-sm shadow-lg shadow-slate-900/20 transition-all active:scale-95 flex justify-between items-center px-5 sm:px-6 cursor-pointer"
        >
          <span class="tracking-wide">Sepete Ekle</span>
          <span class="font-black">{{ formatCurrency(computedProductPrice) }}</span>
        </button>

      </div>
    </div>
  </component>
</template>

<style scoped>
/* İçerik Taştığında Scrollbar Gizleme */
.scrollbar-hide::-webkit-scrollbar {
    display: none;
}
.scrollbar-hide {
    -ms-overflow-style: none;
    scrollbar-width: none;
}

/* Tıklama İkonu Animasyonları */
.animate-fade-in {
  animation: fadeIn 0.2s ease-out forwards;
}

@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.5); }
  to { opacity: 1; transform: scale(1); }
}
</style>