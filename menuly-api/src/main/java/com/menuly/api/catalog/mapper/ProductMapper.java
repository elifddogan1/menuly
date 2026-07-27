package com.menuly.api.catalog.mapper;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.Product;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;

@Component
public class ProductMapper {

    public ProductResponse.Detail toDetail(Product product, String categoryName) {
        return toDetail(product, categoryName, Collections.emptyList());
    }

    public ProductResponse.Detail toDetail(Product product, String categoryName, List<ProductOptionResponse.Detail> options) {
        if (product == null) {
            return null;
        }
        return ProductResponse.Detail.builder()
                .id(product.getId())
                .tenantId(product.getTenantId())
                .categoryId(product.getCategoryId())
                .categoryName(categoryName)
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .isAvailable(product.isAvailable())
                .options(options)
                .preparationComplexity(product.getPreparationComplexity())
                .build();
    }
}
