package com.menuly.api.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.order.entity.Order;
import com.menuly.api.order.entity.enums.OrderStatus;
import com.menuly.api.order.mapper.OrderMapper;
import com.menuly.api.order.repository.OrderRepository;
import com.menuly.api.order.v1.dto.OrderRequest;
import com.menuly.api.order.v1.dto.OrderResponse;
import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.repository.TableSessionRepository;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.entity.enums.SessionStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final TableSessionRepository tableSessionRepository;

    @Transactional
    public OrderResponse.Detail saveOrder(Order order) {
        log.info("Saving order for tenantId: {}", order.getTenantId());
        Order savedOrder = orderRepository.save(order);
        return orderMapper.toDetail(savedOrder);
    }

    @Transactional
    public void recalculateTableSessionTotalAmount(TableSession session) {
        if (session == null) return;
        List<Order> orders = orderRepository.searchOrders(session.getTenantId(), null, session.getId());
        BigDecimal total = orders.stream()
                .filter(o -> o.getStatus() != com.menuly.api.order.entity.enums.OrderStatus.CANCELLED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        session.setTotalAmount(total);
        tableSessionRepository.save(session);
        log.info("Recalculated totalAmount for TableSession {}: {}", session.getId(), total);
    }

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    public OrderResponse.Detail getOrderByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Tenant: Fetching order by id: {} for tenantId (from context): {}", id, tenantId);
        Order order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id + " for tenant: " + tenantId));
        return orderMapper.toDetail(order);
    }

    public List<OrderResponse.Detail> getOrdersForTenant(OrderRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching orders for tenantId (from context): {} with search criteria", tenantId);
        List<Order> orders;
        if (search != null && (search.getStatus() != null || search.getTableSessionId() != null)) {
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
        if (request.getCancelReason() != null) {
            order.setCancelReason(request.getCancelReason());
        }

        // Eğer sipariş tamamlandıysa (READY veya DELIVERED) ve tahmin kaydı varsa, gerçek süreyi hesapla
        if ((request.getStatus() == OrderStatus.READY || request.getStatus() == OrderStatus.DELIVERED)
                && order.getOrderPrediction() != null
                && order.getOrderPrediction().getActualPreparationTime() == null) {
            
            long minutes = java.time.Duration.between(order.getCreatedAt(), java.time.OffsetDateTime.now()).toMinutes();
            order.getOrderPrediction().setActualPreparationTime((int) Math.max(1, minutes));
        }

        Order updatedOrder = orderRepository.save(order);
        recalculateTableSessionTotalAmount(updatedOrder.getTableSession());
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
        recalculateTableSessionTotalAmount(order.getTableSession());
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public OrderResponse.Detail getOrderByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching order by id: {} for tenantId: {}", id, tenantId);
        Order order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Order not found with id: " + id + " for tenant: " + tenantId
                ));

        if (order.getTableSession() == null || order.getTableSession().getSessionStatus() != SessionStatus.OPEN) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "This order belongs to a closed session and is no longer viewable."
            );
        }

        return orderMapper.toDetail(order);
    }

    public List<OrderResponse.Detail> getOrdersForTableSessionForPublic(UUID tenantId, UUID tableSessionId) {
        log.info("Public: Fetching orders for tableSessionId: {} for tenantId: {}", tableSessionId, tenantId);

        TableSession tableSession = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(tableSessionId, tenantId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Table session not found with id: " + tableSessionId + " for tenant: " + tenantId
                ));

        if (tableSession.getSessionStatus() != SessionStatus.OPEN) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "This table session is closed. Orders are no longer viewable."
            );
        }

        List<Order> orders = orderRepository.searchOrders(tenantId, null, tableSessionId);
        return orders.stream()
                .map(orderMapper::toDetail)
                .collect(Collectors.toList());
    }
}
