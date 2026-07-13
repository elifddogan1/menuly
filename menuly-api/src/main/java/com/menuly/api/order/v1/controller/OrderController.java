package com.menuly.api.order.v1.controller;

import com.menuly.api.order.facade.OrderFacade;
import com.menuly.api.order.service.OrderService;
import com.menuly.api.order.v1.dto.OrderRequest;
import com.menuly.api.order.v1.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderFacade orderFacade;
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse.Detail> createOrder(
            @PathVariable UUID tenantId,
            @Valid @RequestBody OrderRequest.Create request) {
        OrderResponse.Detail detail = orderFacade.createOrder(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse.Detail> getOrderById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        OrderResponse.Detail detail = orderService.getOrderById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse.Detail>> getOrders(
            @PathVariable UUID tenantId,
            @ModelAttribute OrderRequest.Search search) {
        List<OrderResponse.Detail> details = orderService.getOrders(tenantId, search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse.Detail> updateOrderStatus(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody OrderRequest.Update request) {
        OrderResponse.Detail detail = orderService.updateOrderStatus(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        orderService.deleteOrder(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
