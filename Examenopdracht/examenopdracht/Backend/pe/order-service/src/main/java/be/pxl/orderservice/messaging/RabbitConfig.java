package be.pxl.orderservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "app.events";
    public static final String ORDER_PLACED_KEY = "order.placed";
    public static final String ORDER_CANCELLED_KEY = "order.cancelled";
    public static final String ORDER_DELIVERED_KEY = "order.delivered";
    public static final String STATUS_QUEUE = "order.status-events";


    @Bean
    TopicExchange appEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }


    @Bean
    Queue orderStatusQueue() {
        return new Queue(STATUS_QUEUE, true);
    }

    @Bean
    Binding orderStatusBinding(
            Queue orderStatusQueue,
            TopicExchange appEventsExchange
    ) {
        return BindingBuilder.bind(orderStatusQueue)
                .to(appEventsExchange)
                .with(ORDER_DELIVERED_KEY);
    }
}
