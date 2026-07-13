package com.menuly.api.order.facade;

import com.menuly.api.order.entity.Order;
import com.menuly.api.order.entity.PaymentTransaction;
import com.menuly.api.order.entity.enums.PaymentTransactionStatus;
import com.menuly.api.order.repository.OrderRepository;
import com.menuly.api.order.service.PaymentTransactionService;
import com.menuly.api.order.v1.dto.PaymentTransactionRequest;
import com.menuly.api.order.v1.dto.PaymentTransactionResponse;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.repository.TableSessionRepository;
import com.menuly.api.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentTransactionFacade {

    private final PaymentTransactionService paymentTransactionService;
    private final TenantRepository tenantRepository;
    private final TableSessionRepository tableSessionRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public PaymentTransactionResponse.Detail createTransaction(UUID tenantId, PaymentTransactionRequest.Create request) {
        log.info("Creating payment transaction via Facade for tenantId: {}, tableSessionId: {}", tenantId, request.getTableSessionId());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        TableSession tableSession = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getTableSessionId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Table session not found with id: " + request.getTableSessionId() + " for tenant: " + tenantId));

        Order order = null;
        if (request.getOrderId() != null) {
            order = orderRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getOrderId(), tenantId)
                    .orElseThrow(() -> new RuntimeException("Order not found with id: " + request.getOrderId() + " for tenant: " + tenantId));
        }

        PaymentTransaction transaction = PaymentTransaction.builder()
                .tenantId(tenantId)
                .tableSession(tableSession)
                .order(order)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentProvider(request.getPaymentProvider())
                .transactionReference(request.getTransactionReference())
                .status(PaymentTransactionStatus.PENDING)
                .rawProviderResponse(request.getRawProviderResponse())
                .build();

        return paymentTransactionService.saveTransaction(transaction);
    }
}
