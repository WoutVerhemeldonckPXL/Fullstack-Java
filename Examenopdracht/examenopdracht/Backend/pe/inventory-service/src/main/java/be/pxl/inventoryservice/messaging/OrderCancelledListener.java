package be.pxl.inventoryservice.messaging;

import be.pxl.inventoryservice.events.OrderCancelledEvent;
import be.pxl.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCancelledListener {
    private final ObjectMapper objectMapper;
    private final InventoryService inventoryService;

    @RabbitListener(queues = RabbitConfig.INVENTORY_QUEUE)
    public void onOrderCancelled(String json) throws Exception {
        OrderCancelledEvent event =
                objectMapper.readValue(json, OrderCancelledEvent.class);
        inventoryService.addItems(event);
    }
}
