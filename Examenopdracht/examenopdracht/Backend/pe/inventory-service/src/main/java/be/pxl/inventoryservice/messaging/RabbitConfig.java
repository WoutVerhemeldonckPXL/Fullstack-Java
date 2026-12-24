package be.pxl.inventoryservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "app.events";
    public static final String ORDER_CANCELLED_KEY = "order.cancelled";
    public static final String INVENTORY_QUEUE = "inventory.order-cancelled";

    @Bean
    TopicExchange appEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue removeReservedItemsQueue() {
        return new Queue(INVENTORY_QUEUE, true);
    }

    @Bean
    Binding removeReservedItemsBinding(
            Queue removeReservedItemsQueue,
            TopicExchange appEventsExchange
    ) {
        return BindingBuilder.bind(removeReservedItemsQueue)
                .to(appEventsExchange)
                .with(ORDER_CANCELLED_KEY);
    }
}
