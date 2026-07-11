# 1. Aşama: Uygulamayı Derleme (Build)
FROM node:20-alpine AS builder
WORKDIR /app

# Bağımlılık listelerini kopyala
COPY package*.json ./

# Bağımlılıkları yükle
RUN npm install

# Tüm kodları kopyala ve Vite ile dist klasörünü üret
COPY . .
RUN npm run build

# 2. Aşama: Çalıştırma (Runtime) - Hafif Nginx Sunucusu
FROM nginx:stable-alpine AS runner

# Vite'ın ürettiği statik 'dist' klasörünü Nginx'in yayın klasörüne kopyala
COPY --from=builder /app/dist /usr/share/nginx/html

# Docker dış dünyasına 80 portunu aç (Nginx varsayılan portu)
EXPOSE 80

# Nginx'i ön planda çalıştır
CMD ["nginx", "-g", "daemon off;"]