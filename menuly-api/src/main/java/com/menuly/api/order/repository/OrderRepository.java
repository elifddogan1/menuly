package com.menuly.api.order.repository;

import com.menuly.api.order.entity.Order;
import com.menuly.api.order.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    Optional<Order> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    @Query("SELECT o FROM Order o WHERE o.tenantId = :tenantId AND o.isDeleted = false " +
           "AND (:status IS NULL OR o.status = :status) " +
           "AND (:tableSessionId IS NULL OR o.tableSession.id = :tableSessionId) " +
           "ORDER BY o.createdAt DESC")
    List<Order> searchOrders(@Param("tenantId") UUID tenantId,
                             @Param("status") OrderStatus status,
                             @Param("tableSessionId") UUID tableSessionId);

    long countByTenantIdAndStatusInAndIsDeletedFalse(UUID tenantId, List<OrderStatus> statuses);
}
