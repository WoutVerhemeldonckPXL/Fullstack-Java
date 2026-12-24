package be.pxl.deliveryservice.services;

import be.pxl.deliveryservice.DeliveryRepository.DeliveryRepository;
import be.pxl.deliveryservice.domein.Delivery;
import be.pxl.deliveryservice.domein.Status;
import be.pxl.deliveryservice.dto.response.DeliveryResponse;
import be.pxl.deliveryservice.events.OrderDeliveredEvent;
import be.pxl.deliveryservice.events.OrderPlacedEvent;
import be.pxl.deliveryservice.messaging.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeliveryService {
    private static final int MAX_ORDERS_PER_DELIVERY = 10;
    private final DeliveryRepository deliveryRepository;
    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;

    public void createDeliveryForOrder(OrderPlacedEvent event) {
        Delivery delivery = deliveryRepository
                .findAvailableForSlot(
                        event.deliveryDate(),
                        event.startTime(),
                        event.endTime(),
                        event.orderId(),
                        MAX_ORDERS_PER_DELIVERY
                )
                .orElseGet(() -> {
                    Delivery newDelivery = new Delivery();
                    newDelivery.setDeliveryDate(event.deliveryDate());
                    newDelivery.setStartTime(event.startTime());
                    newDelivery.setEndTime(event.endTime());
                    return newDelivery;
                });

        if (delivery.getOrderIds().contains(event.orderId())) {
            return; // RabbitMQ kan een bericht opnieuw afleveren.
        }

        if (delivery.getOrderIds().size() >= MAX_ORDERS_PER_DELIVERY) {
            throw new IllegalStateException("Geen capaciteit meer voor dit levermoment");
        }

        delivery.getOrderIds().add(event.orderId());
        deliveryRepository.save(delivery);
    }

    public DeliveryResponse getDeliveryById(UUID deliveryId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery met id " + deliveryId + " werd niet gevonden."
                ));

        return new DeliveryResponse(
                delivery.getId(),
                delivery.getDeliveryDate(),
                delivery.getStartTime(),
                delivery.getEndTime(),
                delivery.getOrderIds()
        );
    }

    public void markOrderDelivered (UUID deliveryId, UUID orderId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery niet gevonden"
                ));

        if (!delivery.getOrderIds().contains(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order hoort niet bij deze delivery"
            );
        }

        OrderDeliveredEvent event = new OrderDeliveredEvent(Status.DELIVERED, orderId);

        String json = objectMapper.valueToTree(event).toString();

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.ORDER_DELIVERED_KEY,
                json
        );
    }
}
