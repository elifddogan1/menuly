package com.menuly.api.catalog.mapper;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.ProductOption;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;

@Component
public class ProductOptionMapper {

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
                .productId(option.getProductId())
                .title(option.getTitle())
                .type(option.getType())
                .isRequired(option.isRequired())
                .values(values)
                .build();
    }
}
