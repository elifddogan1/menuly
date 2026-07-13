package com.menuly.api.order.repository;

import com.menuly.api.order.entity.OrderItemOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderItemOptionRepository extends JpaRepository<OrderItemOption, UUID> {

    List<OrderItemOption> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    Optional<OrderItemOption> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<OrderItemOption> findByOrderItemIdAndTenantIdAndIsDeletedFalse(UUID orderItemId, UUID tenantId);
}
