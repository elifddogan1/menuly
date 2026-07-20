package com.menuly.api.order.v1.controller;

import com.menuly.api.order.service.OrderService;
import com.menuly.api.order.v1.dto.OrderRequest;
import com.menuly.api.order.v1.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse.Detail> getOrderById(
            @PathVariable UUID id) {
        OrderResponse.Detail detail = orderService.getOrderByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse.Detail>> getOrders(
            @org.springdoc.core.annotations.ParameterObject OrderRequest.Search search) {
        List<OrderResponse.Detail> details = orderService.getOrdersForTenant(search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse.Detail> updateOrderStatus(
            @PathVariable UUID id,
            @Valid @RequestBody OrderRequest.Update request) {
        OrderResponse.Detail detail = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable UUID id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
