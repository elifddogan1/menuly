package com.menuly.api.catalog.mapper;

import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.entity.ProductOptionValue;
import com.menuly.api.catalog.v1.dto.ProductOptionValueRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

@Component
public class ProductOptionValueMapper {

    public ProductOptionValue toEntity(UUID tenantId, ProductOption option, ProductOptionValueRequest.Create request) {
        if (request == null) {
            return null;
        }
        return ProductOptionValue.builder()
                .tenantId(tenantId)
                .option(option)
                .name(request.getName())
                .additionalPrice(request.getAdditionalPrice() != null ? request.getAdditionalPrice() : BigDecimal.ZERO)
                .build();
    }

    public ProductOptionValueResponse.Detail toDetail(ProductOptionValue value) {
        if (value == null) {
            return null;
        }
        return ProductOptionValueResponse.Detail.builder()
                .id(value.getId())
                .tenantId(value.getTenantId())
                .optionId(value.getOption() != null ? value.getOption().getId() : null)
                .name(value.getName())
                .additionalPrice(value.getAdditionalPrice())
                .createdAt(value.getCreatedAt())
                .updatedAt(value.getUpdatedAt())
                .build();
    }
}
