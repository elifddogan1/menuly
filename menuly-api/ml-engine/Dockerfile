# Hafif bir Python imajı kullanıyoruz
FROM python:3.10-slim

# Çalışma dizinini ayarlıyoruz
WORKDIR /app

# Önce sadece requirements.txt'yi kopyalayıp bağımlılıkları yüklüyoruz (Cache avantajı için)
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Uygulama kodlarını kopyalıyoruz
COPY . .

# Flask'ın çalışacağı portu dışarı açıyoruz
EXPOSE 5000

# Uygulamayı başlatıyoruz
CMD ["python", "app.py"]