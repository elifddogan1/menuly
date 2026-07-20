package com.menuly.api.catalog.mapper;

import com.menuly.api.catalog.entity.Category;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class CategoryMapper {

    public Category toEntity(UUID tenantId, CategoryRequest.Create request) {
        if (request == null) {
            return null;
        }
        return Category.builder()
                .tenantId(tenantId)
                .name(request.getName())
                .displayOrder(request.getDisplayOrder())
                .build();
    }

    public CategoryResponse.Detail toDetail(Category category) {
        if (category == null) {
            return null;
        }
        return CategoryResponse.Detail.builder()
                .id(category.getId())
                .tenantId(category.getTenantId())
                .name(category.getName())
                .displayOrder(category.getDisplayOrder())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
