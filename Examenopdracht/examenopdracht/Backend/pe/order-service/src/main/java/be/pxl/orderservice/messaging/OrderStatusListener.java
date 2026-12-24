package be.pxl.orderservice.messaging;

import be.pxl.orderservice.events.OrderDeliveredEvent;
import be.pxl.orderservice.services.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusListener {
    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @RabbitListener(queues = RabbitConfig.STATUS_QUEUE)
    public void onOrderDelivered(String json) throws Exception {
        OrderDeliveredEvent event =
                objectMapper.readValue(json, OrderDeliveredEvent.class);
        orderService.changeOrderStatus(event);
    }
}
