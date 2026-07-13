package com.menuly.api.tenant.mapper;

import com.menuly.api.tenant.entity.Tenant;
import com.menuly.api.tenant.v1.dto.TenantRequest;
import com.menuly.api.tenant.v1.dto.TenantResponse;
import org.springframework.stereotype.Component;

@Component
public class TenantMapper {

    public Tenant toEntity(TenantRequest.Create request) {
        if (request == null) {
            return null;
        }
        return Tenant.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .paymentFlowType(request.getPaymentFlowType())
                .isActive(true)
                .build();
    }

    public TenantResponse.Detail toDetail(Tenant tenant) {
        if (tenant == null) {
            return null;
        }
        return TenantResponse.Detail.builder()
                .id(tenant.getId())
                .name(tenant.getName())
                .slug(tenant.getSlug())
                .isActive(tenant.isActive())
                .paymentFlowType(tenant.getPaymentFlowType())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .build();
    }
}
