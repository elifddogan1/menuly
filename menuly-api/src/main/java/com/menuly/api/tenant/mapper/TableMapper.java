package com.menuly.api.tenant.mapper;

import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.v1.dto.TableRequest;
import com.menuly.api.tenant.v1.dto.TableResponse;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class TableMapper {

    public Table toEntity(UUID tenantId, TableRequest.Create request) {
        if (request == null) {
            return null;
        }
        return Table.builder()
                .tenantId(tenantId)
                .tableNo(request.getTableNo())
                .qrHash(java.util.UUID.randomUUID().toString().replace("-", ""))
                .build();
    }

    public TableResponse.Detail toDetail(Table table) {
        if (table == null) {
            return null;
        }
        return TableResponse.Detail.builder()
                .id(table.getId())
                .tenantId(table.getTenantId())
                .tableNo(table.getTableNo())
                .qrHash(table.getQrHash())
                .createdAt(table.getCreatedAt())
                .updatedAt(table.getUpdatedAt())
                .build();
    }
}
