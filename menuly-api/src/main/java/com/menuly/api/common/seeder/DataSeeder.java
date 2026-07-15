package com.menuly.api.common.seeder;

import org.springframework.boot.CommandLineRunner; // Gerekirse
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.tenant.entity.Tenant;
import com.menuly.api.tenant.entity.enums.PaymentFlowType;
import com.menuly.api.tenant.repository.TenantRepository;
import com.menuly.api.user.entity.User;
import com.menuly.api.user.entity.enums.Role;
import com.menuly.api.user.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, 
                      TenantRepository tenantRepository, 
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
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
        
        System.out.println(">>> Demo veriler başarıyla veritabanına yazıldı!");
    }
}
