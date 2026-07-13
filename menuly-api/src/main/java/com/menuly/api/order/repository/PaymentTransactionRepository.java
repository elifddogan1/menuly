package com.menuly.api.order.repository;

import com.menuly.api.order.entity.PaymentTransaction;
import com.menuly.api.order.entity.enums.PaymentMethod;
import com.menuly.api.order.entity.enums.PaymentTransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {

    List<PaymentTransaction> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    Optional<PaymentTransaction> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<PaymentTransaction> findByTableSessionIdAndTenantIdAndIsDeletedFalse(UUID tableSessionId, UUID tenantId);

    List<PaymentTransaction> findByOrderIdAndTenantIdAndIsDeletedFalse(UUID orderId, UUID tenantId);

    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.tenantId = :tenantId AND pt.isDeleted = false " +
           "AND (:status IS NULL OR pt.status = :status) " +
           "AND (:paymentMethod IS NULL OR pt.paymentMethod = :paymentMethod) " +
           "AND (:tableSessionId IS NULL OR pt.tableSession.id = :tableSessionId) " +
           "AND (:orderId IS NULL OR pt.order.id = :orderId) " +
           "ORDER BY pt.createdAt DESC")
    List<PaymentTransaction> searchTransactions(@Param("tenantId") UUID tenantId,
                                                @Param("status") PaymentTransactionStatus status,
                                                @Param("paymentMethod") PaymentMethod paymentMethod,
                                                @Param("tableSessionId") UUID tableSessionId,
                                                @Param("orderId") UUID orderId);
}
