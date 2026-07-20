package com.menuly.api.catalog.mapper;

import com.menuly.api.catalog.entity.Category;
import com.menuly.api.catalog.entity.Product;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
public class ProductMapper {

    public Product toEntity(UUID tenantId, Category category, ProductRequest.Create request) {
        if (request == null) {
            return null;
        }
        return Product.builder()
                .tenantId(tenantId)
                .category(category)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .isAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .build();
    }

    public ProductResponse.Detail toDetail(Product product) {
        return toDetail(product, Collections.emptyList());
    }

    public ProductResponse.Detail toDetail(Product product, List<ProductOptionResponse.Detail> options) {
        if (product == null) {
            return null;
        }
        return ProductResponse.Detail.builder()
                .id(product.getId())
                .tenantId(product.getTenantId())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .isAvailable(product.isAvailable())
                .options(options)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
