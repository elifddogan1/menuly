import { cva } from 'class-variance-authority'

export const buttonVariants = cva(
  // Temel sınıflar: Yuvarlak hatlar, aktifken hafif küçülme (active:scale-95) ve pürüzsüz geçişler
  'inline-flex items-center justify-center whitespace-nowrap rounded-full font-bold ring-offset-background transition-all active:scale-[0.98] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50',
  {
    variants: {
      variant: {
        // Görseldeki ana kırmızı buton (Sepete Ekle, Order Now)
        default: 'bg-[#F05A5B] text-white shadow-xl shadow-red-500/30 hover:bg-[#e54d4e]',
        
        // İkincil işlemler veya miktar artırma/azaltma butonları için
        secondary: 'bg-red-50 text-[#F05A5B] hover:bg-red-100',
        
        // Kategori seçimi pasif durumu veya form inputları yanındaki butonlar
        outline: 'border border-gray-200 bg-white text-gray-700 hover:bg-gray-50',
        
        // Sadece ikon içeren veya arka plansız butonlar
        ghost: 'hover:bg-gray-100 text-gray-700',
      },
      size: {
        default: 'h-12 px-6 py-3 text-[15px]',
        sm: 'h-9 px-4 text-xs',
        lg: 'h-14 px-8 text-lg',
        icon: 'h-10 w-10', // Sepetteki +/- veya geri butonları için
      },
    },
    defaultVariants: {
      variant: 'default',
      size: 'default',
    },
  }
)