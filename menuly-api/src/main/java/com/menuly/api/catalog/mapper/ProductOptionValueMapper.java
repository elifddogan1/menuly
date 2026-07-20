package com.menuly.api.catalog.mapper;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.ProductOptionValue;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;

@Component
public class ProductOptionValueMapper {

    public ProductOptionValueResponse.Detail toDetail(ProductOptionValue value) {
        if (value == null) {
            return null;
        }
        return ProductOptionValueResponse.Detail.builder()
                .id(value.getId())
                .tenantId(value.getTenantId())
                .optionId(value.getOptionId())
                .name(value.getName())
                .additionalPrice(value.getAdditionalPrice())
                .build();
    }
}
