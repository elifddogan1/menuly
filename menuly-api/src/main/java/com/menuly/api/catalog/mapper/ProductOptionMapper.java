package com.menuly.api.catalog.mapper;

import com.menuly.api.catalog.entity.Product;
import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.v1.dto.ProductOptionRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
public class ProductOptionMapper {

    public ProductOption toEntity(UUID tenantId, Product product, ProductOptionRequest.Create request) {
        if (request == null) {
            return null;
        }
        return ProductOption.builder()
                .tenantId(tenantId)
                .product(product)
                .title(request.getTitle())
                .type(request.getType())
                .isRequired(request.getIsRequired() != null ? request.getIsRequired() : false)
                .build();
    }

    public ProductOptionResponse.Detail toDetail(ProductOption option) {
        return toDetail(option, Collections.emptyList());
    }

    public ProductOptionResponse.Detail toDetail(ProductOption option, List<ProductOptionValueResponse.Detail> values) {
        if (option == null) {
            return null;
        }
        return ProductOptionResponse.Detail.builder()
                .id(option.getId())
                .tenantId(option.getTenantId())
                .productId(option.getProduct() != null ? option.getProduct().getId() : null)
                .title(option.getTitle())
                .type(option.getType())
                .isRequired(option.isRequired())
                .values(values)
                .createdAt(option.getCreatedAt())
                .updatedAt(option.getUpdatedAt())
                .build();
    }
}
