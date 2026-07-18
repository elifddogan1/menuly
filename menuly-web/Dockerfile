# 1. Aşama: Uygulamayı Derleme (Build)
FROM node:20-alpine AS builder
WORKDIR /app

# Bağımlılık listelerini kopyala
COPY package*.json ./

# Bağımlılıkları yükle
RUN npm install

# Tüm kodları kopyala
COPY . .

# API adresini Nginx reverse proxy'ye yönlendirecek şekilde build argümanı olarak tanımlıyoruz
ARG VITE_API_URL=/api/v1
ENV VITE_API_URL=$VITE_API_URL

# Vite ile dist klasörünü üret
RUN npm run build

# 2. Aşama: Çalıştırma (Runtime) - Hafif Nginx Sunucusu
FROM nginx:stable-alpine AS runner

# Özel Nginx konfigürasyonumuzu kopyalıyoruz (SPA ve API yönlendirmesi için)
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Vite'ın ürettiği statik 'dist' klasörünü Nginx'in yayın klasörüne kopyala
COPY --from=builder /app/dist /usr/share/nginx/html

# Docker dış dünyasına 80 portunu aç (Nginx varsayılan portu)
EXPOSE 80

# Nginx'i ön planda çalıştır
CMD ["nginx", "-g", "daemon off;"]