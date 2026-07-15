package com.menuly.api.order.service;

import com.menuly.api.order.entity.Order;
import com.menuly.api.order.mapper.OrderMapper;
import com.menuly.api.order.repository.OrderRepository;
import com.menuly.api.order.v1.dto.OrderRequest;
import com.menuly.api.order.v1.dto.OrderResponse;
import com.menuly.api.security.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse.Detail saveOrder(Order order) {
        log.info("Saving order for tenantId: {}", order.getTenantId());
        Order savedOrder = orderRepository.save(order);
        return orderMapper.toDetail(savedOrder);
    }

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    public OrderResponse.Detail getOrderByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        return getOrderByIdForPublic(tenantId, id);
    }

    public List<OrderResponse.Detail> getOrdersForTenant(OrderRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching orders for tenantId (from context): {} with search criteria", tenantId);
        List<Order> orders;
        if (search != null) {
            orders = orderRepository.searchOrders(tenantId, search.getStatus(), search.getTableSessionId());
        } else {
            orders = orderRepository.findByTenantIdAndIsDeletedFalse(tenantId);
        }
        return orders.stream()
                .map(orderMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse.Detail updateOrderStatus(UUID id, OrderRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating order status with id: {} for tenantId (from context): {}", id, tenantId);
        Order order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id + " for tenant: " + tenantId));

        order.setStatus(request.getStatus());
        if (request.getOrderNote() != null) {
            order.setOrderNote(request.getOrderNote());
        }

        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toDetail(updatedOrder);
    }

    @Transactional
    public void deleteOrder(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting order with id: {} for tenantId (from context): {}", id, tenantId);
        Order order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id + " for tenant: " + tenantId));

        order.setDeleted(true);
        if (order.getOrderItems() != null) {
            order.getOrderItems().forEach(item -> {
                item.setDeleted(true);
                if (item.getOrderItemOptions() != null) {
                    item.getOrderItemOptions().forEach(option -> option.setDeleted(true));
                }
            });
        }
        orderRepository.save(order);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public OrderResponse.Detail getOrderByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching order by id: {} for tenantId: {}", id, tenantId);
        Order order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id + " for tenant: " + tenantId));
        return orderMapper.toDetail(order);
    }
}
