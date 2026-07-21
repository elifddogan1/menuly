package com.menuly.api.catalog.application.listener;

import com.menuly.api.catalog.domain.event.CategoryDeletedEvent;
import com.menuly.api.common.messaging.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class CategoryMessagingListener {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCategoryDeletedEvent(CategoryDeletedEvent event) {
        log.info("Sending CategoryDeletedEvent to RabbitMQ. CategoryID: {}, TenantID: {}", 
                event.categoryId(), event.tenantId());
        
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.MENULY_EXCHANGE,
                RabbitMQConfig.CATALOG_EVENTS_ROUTING_KEY,
                event
        );
        log.info("CategoryDeletedEvent successfully published to RabbitMQ.");
    }
}
