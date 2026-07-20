package com.menuly.api.catalog.domain.event;

import java.util.UUID;

/**
 * Domain Event: Bir kategori silindiğinde fırlatılan değişmez (immutable) olay nesnesi.
 */
public record CategoryDeletedEvent(
        UUID categoryId,
        UUID tenantId
) {
}