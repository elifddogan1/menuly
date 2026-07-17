<script setup>
import { ref, computed, watch } from 'vue';
import BaseDrawer from '../base/BaseDrawer.vue';
import BaseModal from '../base/BaseModal.vue';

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

  // Check required options
  if (props.product.options) {
    for (const opt of props.product.options) {
      const selected = selectedOptions.value[opt.id];
      const isRequired = opt.required || opt.isRequired;
      if (isRequired) {
        if (opt.type === 'SINGLE' && !selected) {
          alert(`Lütfen "${opt.title}" seçeneğini belirleyin.`);
          return;
        }
        if (opt.type === 'MULTIPLE' && (!Array.isArray(selected) || selected.length === 0)) {
          alert(`Lütfen en az bir "${opt.title}" seçeneği belirleyin.`);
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
    <div v-if="product" class="text-gray-900 flex flex-col h-full">
      <!-- Header -->
      <div class="flex justify-between items-start mb-4">
        <div>
          <h3 class="text-base font-black text-slate-800">{{ product.name }}</h3>
          <span class="text-xs text-[#991B1B] font-extrabold mt-1 block">{{ formatCurrency(product.price) }}</span>
        </div>
        <button @click="$emit('close')" class="w-8 h-8 flex items-center justify-center rounded-full bg-gray-100 text-gray-500 cursor-pointer">
          ✕
        </button>
      </div>

      <!-- Options Container (Scrollable) -->
      <div class="flex-1 overflow-y-auto space-y-5 pr-1 py-1 max-h-[50vh]">
        <div v-for="opt in product.options" :key="opt.id" class="space-y-2 border-b border-slate-50 pb-4 last:border-b-0">
          <div class="flex justify-between items-center">
            <span class="text-xs font-black text-slate-800 uppercase tracking-wider">
              {{ opt.title }}
            </span>
            <span v-if="opt.required || opt.isRequired" class="text-[9px] bg-red-50 text-[#991B1B] font-black uppercase px-2 py-0.5 rounded-full">
              Zorunlu
            </span>
          </div>

          <!-- Single Choice -->
          <div v-if="opt.type === 'SINGLE'" class="space-y-2">
            <label 
              v-for="val in opt.values" 
              :key="val.id"
              class="flex items-center justify-between p-3 rounded-2xl bg-slate-50 hover:bg-slate-100 border border-slate-100 cursor-pointer text-xs font-bold text-slate-700 transition"
            >
              <div class="flex items-center gap-3">
                <input 
                  type="radio" 
                  :name="opt.id" 
                  v-model="selectedOptions[opt.id]" 
                  :value="val.id"
                  class="accent-[#991B1B] w-5 h-5 focus:ring-[#991B1B]"
                />
                <span>{{ val.name }}</span>
              </div>
              <span v-if="val.additionalPrice > 0" class="text-[#991B1B] font-extrabold text-[11px]">+ {{ formatCurrency(val.additionalPrice) }}</span>
            </label>
          </div>

          <!-- Multiple Choice -->
          <div v-else-if="opt.type === 'MULTIPLE'" class="space-y-2">
            <label 
              v-for="val in opt.values" 
              :key="val.id"
              class="flex items-center justify-between p-3 rounded-2xl bg-slate-50 hover:bg-slate-100 border border-slate-100 cursor-pointer text-xs font-bold text-slate-700 transition"
            >
              <div class="flex items-center gap-3">
                <input 
                  type="checkbox" 
                  v-model="selectedOptions[opt.id]" 
                  :value="val.id"
                  class="accent-[#991B1B] w-5 h-5 rounded focus:ring-[#991B1B]"
                />
                <span>{{ val.name }}</span>
              </div>
              <span v-if="val.additionalPrice > 0" class="text-[#991B1B] font-extrabold text-[11px]">+ {{ formatCurrency(val.additionalPrice) }}</span>
            </label>
          </div>
        </div>
      </div>

      <!-- Quantity and Confirm -->
      <div class="pt-4 border-t border-slate-150 mt-4 flex items-center justify-between gap-4">
        <!-- Quantity adjuster -->
        <div class="flex items-center border border-slate-200 rounded-full bg-gray-50 p-1 border-gray-100">
          <button 
            @click="quantity = Math.max(1, quantity - 1)" 
            class="w-10 h-10 flex items-center justify-center rounded-full bg-white shadow-sm text-gray-650 font-medium hover:bg-slate-100 transition cursor-pointer active:scale-95"
          >
            -
          </button>
          <span class="w-10 text-center font-bold">{{ quantity }}</span>
          <button 
            @click="quantity++" 
            class="w-10 h-10 flex items-center justify-center rounded-full bg-[#991B1B] shadow-sm text-white font-medium hover:bg-[#7F1D1D] transition cursor-pointer active:scale-95"
          >
            +
          </button>
        </div>

        <!-- Confirm Add -->
        <button 
          @click="handleConfirm"
          class="flex-1 bg-[#991B1B] hover:bg-[#7F1D1D] text-white py-4 rounded-full font-bold shadow-lg shadow-red-800/30 transition-transform active:scale-95 flex items-center justify-center gap-1.5 cursor-pointer"
        >
          Ekle - {{ formatCurrency(computedProductPrice) }}
        </button>
      </div>
    </div>
  </component>
</template>
