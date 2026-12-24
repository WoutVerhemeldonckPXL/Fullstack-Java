package be.pxl.deliveryservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "app.events";
    public static final String DELIVERY_QUEUE = "delivery.order-events";
    public static final String ORDER_PLACED_KEY = "order.placed";
    public static final String ORDER_DELIVERED_KEY = "order.delivered";

    @Bean
    TopicExchange appEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue deliveryOrderQueue() {
        return new Queue(DELIVERY_QUEUE, true);
    }

    @Bean
    Binding deliveryOrderBinding(
            Queue deliveryOrderQueue,
            TopicExchange appEventsExchange
    ) {
        return BindingBuilder.bind(deliveryOrderQueue)
                .to(appEventsExchange)
                .with(ORDER_PLACED_KEY);
    }
}
