package com.menuly.api.tenant.mapper;

import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.entity.enums.PaymentStatus;
import com.menuly.api.tenant.entity.enums.SessionStatus;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

@Component
public class TableSessionMapper {

    public TableSession toEntity(UUID tenantId, Table table) {
        if (table == null) {
            return null;
        }
        return TableSession.builder()
                .tenantId(tenantId)
                .table(table)
                .sessionStatus(SessionStatus.OPEN)
                .paymentStatus(PaymentStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();
    }

    public TableSessionResponse.Detail toDetail(TableSession session) {
        if (session == null) {
            return null;
        }
        return TableSessionResponse.Detail.builder()
                .id(session.getId())
                .tenantId(session.getTenantId())
                .tableId(session.getTable().getId())
                .tableNo(session.getTable().getTableNo())
                .sessionStatus(session.getSessionStatus())
                .paymentStatus(session.getPaymentStatus())
                .totalAmount(session.getTotalAmount())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }
}
