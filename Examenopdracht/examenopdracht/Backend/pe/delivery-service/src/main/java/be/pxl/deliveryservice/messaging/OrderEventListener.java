package be.pxl.deliveryservice.messaging;

import be.pxl.deliveryservice.events.OrderPlacedEvent;
import be.pxl.deliveryservice.services.DeliveryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventListener {
    private final ObjectMapper objectMapper;
    private final DeliveryService deliveryService;

    @RabbitListener(queues = RabbitConfig.DELIVERY_QUEUE)
    public void onOrderPlaced(String json) throws Exception {
        OrderPlacedEvent event =
                objectMapper.readValue(json, OrderPlacedEvent.class);

        deliveryService.createDeliveryForOrder(
                event
        );
    }
}
