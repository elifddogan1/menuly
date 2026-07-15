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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/orders")
@RequiredArgsConstructor
public class PublicOrderController {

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
        OrderResponse.Detail detail = orderService.getOrderByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }
}
