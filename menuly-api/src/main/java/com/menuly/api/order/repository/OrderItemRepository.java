package com.menuly.api.order.repository;

import com.menuly.api.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    Optional<OrderItem> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<OrderItem> findByOrderIdAndTenantIdAndIsDeletedFalse(UUID orderId, UUID tenantId);
}
