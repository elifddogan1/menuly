package com.menuly.api.order.mapper;

import com.menuly.api.order.entity.Order;
import com.menuly.api.order.entity.OrderItem;
import com.menuly.api.order.entity.OrderItemOption;
import com.menuly.api.order.v1.dto.OrderResponse;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse.Detail toDetail(Order order) {
        if (order == null) {
            return null;
        }

        List<OrderResponse.ItemDetail> itemDetails = new ArrayList<>();
        if (order.getOrderItems() != null) {
            itemDetails = order.getOrderItems().stream()
                    .map(this::toItemDetail)
                    .collect(Collectors.toList());
        }

        return OrderResponse.Detail.builder()
                .id(order.getId())
                .tenantId(order.getTenantId())
                .tableSessionId(order.getTableSession() != null ? order.getTableSession().getId() : null)
                .tableNo(order.getTableSession() != null && order.getTableSession().getTable() != null 
                        ? order.getTableSession().getTable().getTableNo() : null)
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .orderNote(order.getOrderNote())
                .cancelReason(order.getCancelReason())
                .orderItems(itemDetails)
                .estimatedPreparationTime(order.getOrderPrediction() != null 
                        ? order.getOrderPrediction().getEstimatedPreparationTime() : null)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public OrderResponse.ItemDetail toItemDetail(OrderItem item) {
        if (item == null) {
            return null;
        }

        List<OrderResponse.ItemOptionDetail> optionDetails = new ArrayList<>();
        if (item.getOrderItemOptions() != null) {
            optionDetails = item.getOrderItemOptions().stream()
                    .map(this::toItemOptionDetail)
                    .collect(Collectors.toList());
        }

        return OrderResponse.ItemDetail.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .orderItemOptions(optionDetails)
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }

    public OrderResponse.ItemOptionDetail toItemOptionDetail(OrderItemOption option) {
        if (option == null) {
            return null;
        }

        return OrderResponse.ItemOptionDetail.builder()
                .id(option.getId())
                .optionValueId(option.getOptionValueId())
                .optionTitle(option.getOptionTitle())
                .valueName(option.getValueName())
                .additionalPrice(option.getAdditionalPrice())
                .createdAt(option.getCreatedAt())
                .updatedAt(option.getUpdatedAt())
                .build();
    }
}
