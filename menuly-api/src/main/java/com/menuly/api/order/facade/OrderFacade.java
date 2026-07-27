package com.menuly.api.order.facade;

import com.menuly.api.catalog.infrastructure.persistence.entity.ProductJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionValueJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductOptionValueRepository;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductRepository;
import com.menuly.api.ml.application.MlEngineService;
import com.menuly.api.order.entity.Order;
import com.menuly.api.order.entity.OrderPrediction;
import com.menuly.api.order.entity.OrderItem;
import com.menuly.api.order.entity.OrderItemOption;
import com.menuly.api.order.entity.enums.OrderStatus;
import com.menuly.api.order.repository.OrderRepository;
import com.menuly.api.order.service.OrderService;
import com.menuly.api.order.v1.dto.OrderRequest;
import com.menuly.api.order.v1.dto.OrderResponse;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.repository.TableSessionRepository;
import com.menuly.api.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderFacade {

    private final OrderService orderService;
    private final TenantRepository tenantRepository;
    private final TableSessionRepository tableSessionRepository;
    private final SpringDataProductRepository productRepository;
    private final SpringDataProductOptionValueRepository productOptionValueRepository;
    private final OrderRepository orderRepository;
    private final MlEngineService mlEngineService;

    @Transactional
    public OrderResponse.Detail createOrder(UUID tenantId, OrderRequest.Create request) {
        log.info("Creating order via Facade for tenantId: {}, tableSessionId: {}", tenantId, request.getTableSessionId());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        TableSession tableSession = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getTableSessionId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Table session not found with id: " + request.getTableSessionId() + " for tenant: " + tenantId));

        Order order = Order.builder()
                .tenantId(tenantId)
                .tableSession(tableSession)
                .status(OrderStatus.PENDING)
                .orderNote(request.getOrderNote())
                .totalAmount(BigDecimal.ZERO)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalComplexity = 0;

        for (OrderRequest.Item itemReq : request.getItems()) {
            ProductJpaEntity product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(itemReq.getProductId(), tenantId)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + itemReq.getProductId() + " for tenant: " + tenantId));

            OrderItem orderItem = OrderItem.builder()
                    .tenantId(tenantId)
                    .order(order)
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            List<OrderItemOption> itemOptions = new ArrayList<>();
            BigDecimal optionsPrice = BigDecimal.ZERO;

            if (itemReq.getOptions() != null) {
                for (OrderRequest.ItemOption optionReq : itemReq.getOptions()) {
                    ProductOptionValueJpaEntity optionValue = productOptionValueRepository.findByIdAndTenantIdAndIsDeletedFalse(optionReq.getOptionValueId(), tenantId)
                            .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + optionReq.getOptionValueId() + " for tenant: " + tenantId));

                    if (optionValue.getOption() == null || optionValue.getOption().getProduct() == null ||
                        !optionValue.getOption().getProduct().getId().equals(product.getId())) {
                        throw new RuntimeException("Product option value " + optionValue.getId() + " is not valid for product " + product.getId());
                    }

                    OrderItemOption itemOption = OrderItemOption.builder()
                            .tenantId(tenantId)
                            .orderItem(orderItem)
                            .optionValueId(optionValue.getId())
                            .optionTitle(optionValue.getOption().getTitle())
                            .valueName(optionValue.getName())
                            .additionalPrice(optionValue.getAdditionalPrice())
                            .build();

                    itemOptions.add(itemOption);
                    optionsPrice = optionsPrice.add(optionValue.getAdditionalPrice());
                }
            }

            orderItem.setOrderItemOptions(itemOptions);
            BigDecimal itemTotal = product.getPrice().add(optionsPrice).multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            orderItems.add(orderItem);

            // Ürünün zorluk seviyesi ve adet bilgisine göre toplam karmaşıklığı hesapla
            totalComplexity += product.getPreparationComplexity() * itemReq.getQuantity();
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        // ML Engine Tahmin Flow
        try {
            long activeOrdersCount = orderRepository.countByTenantIdAndStatusInAndIsDeletedFalse(
                    tenantId, List.of(OrderStatus.PENDING, OrderStatus.PREPARING));

            List<Double> featuresList = List.of((double) activeOrdersCount, (double) totalComplexity);
            double predictedMinutes = mlEngineService.predictWaitTime(tenantId, featuresList);

            OrderPrediction prediction = OrderPrediction.builder()
                    .order(order)
                    .features(new double[]{(double) activeOrdersCount, (double) totalComplexity})
                    .estimatedPreparationTime((int) Math.round(predictedMinutes))
                    .build();
            
            order.setOrderPrediction(prediction);
            log.info("ML Prediction successful. Queue count: {}, Total Complexity: {}, Predicted Wait Time: {} mins",
                    activeOrdersCount, totalComplexity, prediction.getEstimatedPreparationTime());
        } catch (Exception e) {
            log.error("Failed to compute ML prediction for order. Saving order without prediction.", e);
        }

        OrderResponse.Detail savedOrderDetail = orderService.saveOrder(order);
        orderService.recalculateTableSessionTotalAmount(tableSession);
        return savedOrderDetail;
    }
}
