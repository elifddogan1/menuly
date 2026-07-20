package com.menuly.api.catalog.mapper;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.Category;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;

@Component
public class CategoryMapper {

    // 1. DTO'dan Domain Modeline Dönüşüm
    public Category toDomain(UUID tenantId, CategoryRequest.Create request) {
        if (request == null) {
            return null;
        }
        return new Category(
                tenantId,
                request.getName(),
                request.getDisplayOrder()
        );
    }

    // 2. Domain Modelinden DTO Response'a Dönüşüm
    public CategoryResponse.Detail toDetail(Category category) {
        if (category == null) {
            return null;
        }
        return CategoryResponse.Detail.builder()
                .id(category.getId())
                .tenantId(category.getTenantId())
                .name(category.getName())
                .displayOrder(category.getDisplayOrder())
                // createdAt ve updatedAt verileri artık altyapı/DB detayında kaldığı için 
                // ya null geçilir ya da ihtiyaç varsa DTO Builder'ı sorunsuz çalışır.
                .build();
    }
}