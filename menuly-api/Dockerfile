# 1. Aşama: Uygulamayı Derleme (Build) - JDK 23 ve Maven Kullanıyoruz
FROM maven:3-eclipse-temurin-23 AS build
WORKDIR /app

# Bağımlılıkları önbelleğe almak ve hızlanmak için önce sadece pom.xml kopyalanır
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Kaynak kodları kopyala ve paketle (Jar üret)
COPY src ./src
RUN mvn clean package -DskipTests

# 2. Aşama: Sadece Çalıştırma (Runtime) - Hafif JRE 23 Kullanıyoruz
FROM eclipse-temurin:23-jre-alpine
WORKDIR /app

# Güvenlik için root yetkisi olmayan bir kullanıcı ve grup oluşturuyoruz
RUN addgroup -S spring && adduser -S spring -G spring

# Derleme aşamasından oluşan JAR dosyasını kopyala ve sahipliğini spring kullanıcısına ata
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Local storage kullanılma ihtimaline karşı uploads dizinini oluşturup yetkilendiriyoruz
RUN mkdir -p uploads && chown -R spring:spring /app

# Uygulamayı bu güvenli kullanıcıyla çalıştırıyoruz
USER spring

# Uygulamanın çalışacağı port
EXPOSE 8080

# Uygulamayı başlat
ENTRYPOINT ["java", "-jar", "app.jar"]