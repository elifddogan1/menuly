package com.menuly.api.common.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String MENULY_EXCHANGE = "menuly.exchange";
    public static final String KITCHEN_ORDERS_QUEUE = "kitchen.orders.queue";
    public static final String CATALOG_EVENTS_QUEUE = "catalog.events.queue";
    
    public static final String KITCHEN_ORDERS_ROUTING_KEY = "kitchen.orders.routing-key";
    public static final String CATALOG_EVENTS_ROUTING_KEY = "catalog.events.routing-key";

    @Bean
    public TopicExchange menulyExchange() {
        return new TopicExchange(MENULY_EXCHANGE);
    }

    @Bean
    public Queue kitchenOrdersQueue() {
        return QueueBuilder.durable(KITCHEN_ORDERS_QUEUE).build();
    }

    @Bean
    public Queue catalogEventsQueue() {
        return QueueBuilder.durable(CATALOG_EVENTS_QUEUE).build();
    }

    @Bean
    public Binding bindingKitchen(Queue kitchenOrdersQueue, TopicExchange menulyExchange) {
        return BindingBuilder.bind(kitchenOrdersQueue).to(menulyExchange).with(KITCHEN_ORDERS_ROUTING_KEY);
    }

    @Bean
    public Binding bindingCatalog(Queue catalogEventsQueue, TopicExchange menulyExchange) {
        return BindingBuilder.bind(catalogEventsQueue).to(menulyExchange).with(CATALOG_EVENTS_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
