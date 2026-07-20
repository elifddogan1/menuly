package com.menuly.api.catalog.application.listener;

import com.menuly.api.catalog.application.ProductApplicationService; // Senin Ürün Servisin
import com.menuly.api.catalog.domain.event.CategoryDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class CategoryEventListener {

    private final ProductApplicationService productApplicationService;

    /**
     * CategoryDeletedEvent fırlatıldığında VE Kategori silme işlemi DB'ye 
     * başarıyla kaydolduğunda (AFTER_COMMIT) çalışır.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCategoryDeleted(CategoryDeletedEvent event) {
        log.info("CategoryDeletedEvent alındı! Category ID: {}, Tenant ID: {}. İlgili ürünler pasife çekiliyor...", 
                event.categoryId(), event.tenantId());

        // ProductApplicationService içindeki ilgili metodu çağırıyoruz:
        productApplicationService.deactivateProductsByCategoryId(event.categoryId(), event.tenantId());
    }
}