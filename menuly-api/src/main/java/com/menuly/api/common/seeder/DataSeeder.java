package com.menuly.api.common.seeder;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.catalog.infrastructure.persistence.entity.CategoryJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataCategoryRepository;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductRepository;
import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.entity.Tenant;
import com.menuly.api.tenant.entity.enums.PaymentFlowType;
import com.menuly.api.tenant.repository.TableRepository;
import com.menuly.api.tenant.repository.TenantRepository;
import com.menuly.api.user.entity.User;
import com.menuly.api.user.entity.enums.Role;
import com.menuly.api.user.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final TableRepository tableRepository;
    private final SpringDataCategoryRepository categoryRepository;
    private final SpringDataProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, 
                      TenantRepository tenantRepository, 
                      TableRepository tableRepository,
                      SpringDataCategoryRepository categoryRepository,
                      SpringDataProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.tableRepository = tableRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            seedData();
        }
    }

    private void seedData() {
        Tenant tenant = Tenant.builder()
                .name("Test Store")
                .slug("test-store")
                .paymentFlowType(PaymentFlowType.CASH)
                .isActive(true)
                .settingsPassword("1234")
                .build();

        tenantRepository.save(tenant);

        User adminUser = User.builder()
                .email("admin@menuly.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ROLE_ADMIN)
                .tenantId(null)
                .isActive(true)
                .build();

        userRepository.save(adminUser); 

        User tenantUser = User.builder()
                .email("tenant@menuly.com")
                .passwordHash(passwordEncoder.encode("tenant123"))
                .role(Role.ROLE_TENANT)
                .tenantId(tenant.getId())
                .isActive(true)
                .build();

        userRepository.save(tenantUser);        

        // Seed Tables
        for (int i = 1; i <= 8; i++) {
            Table table = Table.builder()
                    .tenantId(tenant.getId())
                    .tableNo("Masa " + i)
                    .qrHash(UUID.randomUUID().toString())
                    .build();
            tableRepository.save(table);
        }

        // Seed Categories (Yeni CategoryJpaEntity kullanılıyor)
        CategoryJpaEntity catStarters = CategoryJpaEntity.builder()
                .tenantId(tenant.getId())
                .name("Başlangıçlar")
                .displayOrder(1)
                .build();
        CategoryJpaEntity catMains = CategoryJpaEntity.builder()
                .tenantId(tenant.getId())
                .name("Ana Yemekler")
                .displayOrder(2)
                .build();
        CategoryJpaEntity catDrinks = CategoryJpaEntity.builder()
                .tenantId(tenant.getId())
                .name("İçecekler")
                .displayOrder(3)
                .build();

        categoryRepository.save(catStarters);
        categoryRepository.save(catMains);
        categoryRepository.save(catDrinks);

        // Seed Products
        ProductJpaEntity p1 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catStarters)
                .name("Günün Çorbası")
                .description("Sıcak ve lezzetli günlük ev çorbası.")
                .price(new BigDecimal("120.00"))
                .isAvailable(true)
                .build();
        ProductJpaEntity p2 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catStarters)
                .name("Patates Kızartması")
                .description("Çıtır patates dilimleri, sos eşliğinde.")
                .price(new BigDecimal("150.00"))
                .isAvailable(true)
                .build();

        ProductJpaEntity p3 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catMains)
                .name("Kasap Köfte")
                .description("Izgara köfte, pilav ve közlenmiş biber ile.")
                .price(new BigDecimal("350.00"))
                .isAvailable(true)
                .build();
        ProductJpaEntity p4 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catMains)
                .name("Tavuk Şiş")
                .description("Marine edilmiş tavuk göğsü, garnitür ile.")
                .price(new BigDecimal("310.00"))
                .isAvailable(true)
                .build();

        ProductJpaEntity p5 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catDrinks)
                .name("Kola")
                .description("Kutu soğuk içecek.")
                .price(new BigDecimal("60.00"))
                .isAvailable(true)
                .build();
        ProductJpaEntity p6 = ProductJpaEntity.builder()
                .tenantId(tenant.getId())
                .category(catDrinks)
                .name("Ayran")
                .description("Doğal ve taze yayık ayranı.")
                .price(new BigDecimal("40.00"))
                .isAvailable(true)
                .build();

        productRepository.save(p1);
        productRepository.save(p2);
        productRepository.save(p3);
        productRepository.save(p4);
        productRepository.save(p5);
        productRepository.save(p6);
        
        System.out.println(">>> Demo veriler (Masalar, Kategoriler, Ürünler) başarıyla veritabanına yazıldı!");
    }
}