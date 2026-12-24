package be.pxl.orderservice.services;

import be.pxl.orderservice.client.InventoryClient;
import be.pxl.orderservice.client.RecipeClient;
import be.pxl.orderservice.domain.DeliverySlot;
import be.pxl.orderservice.domain.Order;
import be.pxl.orderservice.domain.Status;
import be.pxl.orderservice.dto.requests.CreateOrderRequest;
import be.pxl.orderservice.dto.requests.ReserveInventoryRequest;
import be.pxl.orderservice.dto.responses.AvailableDeliverySlotResponse;
import be.pxl.orderservice.dto.responses.StatusResposne;
import be.pxl.orderservice.events.OrderCancelledEvent;
import be.pxl.orderservice.events.OrderPlacedEvent;
import be.pxl.orderservice.events.OrderDeliveredEvent;
import be.pxl.orderservice.exceptions.DeliverySlotFullException;
import be.pxl.orderservice.exceptions.OrderNotFoundException;
import be.pxl.orderservice.messaging.RabbitConfig;
import be.pxl.orderservice.repository.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final RecipeClient recipeClient;
    private final InventoryClient inventoryClient;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${order.delivery-slot.max-orders:10}")
    private int maxOrdersPerSlot;

    public Order placeOrder(CreateOrderRequest request) {
        DeliverySlot slot = request.deliverySlot();
        long ordersInSlot = orderRepository
                .countByDeliverySlotDeliveryDateAndDeliverySlotStartTimeAndDeliverySlotEndTime(
                        slot.getDeliveryDate(), slot.getStartTime(), slot.getEndTime());
        if (ordersInSlot >= maxOrdersPerSlot) {
            throw new DeliverySlotFullException("Dit delivery slot is vol");
        }

        List<String> recipeNames = new ArrayList<>();
        for (String recipeName : request.recipeNames()) {
            recipeClient.getRecipe(recipeName);
            inventoryClient.reserve(recipeName,
                    new ReserveInventoryRequest(recipeName, request.amountOfPersons()));
            recipeNames.add(recipeName);
        }

        Order order = new Order();
        order.setRecipeNames(recipeNames);
        order.setAmoutOfPersons(request.amountOfPersons());
        order.setDeliverySlot(slot);
        order.setStatus(Status.PLACED);

        Order orderSaved = orderRepository.save(order);
        DeliverySlot savedSlot = orderSaved.getDeliverySlot();

        OrderPlacedEvent event = new OrderPlacedEvent(
                orderSaved.getId(),
                savedSlot.getDeliveryDate(),
                savedSlot.getStartTime(),
                savedSlot.getEndTime()
        );

        try {
            String json = objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.ORDER_PLACED_KEY,
                    json
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Order event kon niet worden aangemaakt", e);
        }

        return orderSaved;
    }

    public List<AvailableDeliverySlotResponse> getAvailableDeliverySlots() {
        LocalDate firstDeliveryDate = LocalDate.now().plusDays(1);
        List<LocalTime[]> deliveryWindows = List.of(
                new LocalTime[]{LocalTime.of(9, 0), LocalTime.of(11, 0)},
                new LocalTime[]{LocalTime.of(11, 0), LocalTime.of(13, 0)},
                new LocalTime[]{LocalTime.of(13, 0), LocalTime.of(15, 0)},
                new LocalTime[]{LocalTime.of(15, 0), LocalTime.of(17, 0)}
        );

        List<AvailableDeliverySlotResponse> availableSlots = new ArrayList<>();
        for (int day = 0; day < 7; day++) {
            LocalDate deliveryDate = firstDeliveryDate.plusDays(day);
            for (LocalTime[] window : deliveryWindows) {
                long ordersInSlot = orderRepository
                        .countByDeliverySlotDeliveryDateAndDeliverySlotStartTimeAndDeliverySlotEndTime(
                                deliveryDate, window[0], window[1]);
                if (ordersInSlot < maxOrdersPerSlot) {
                    availableSlots.add(new AvailableDeliverySlotResponse(
                            deliveryDate, window[0], window[1]));
                }
            }
        }
        return availableSlots;
    }

    public StatusResposne getOrderStatus (UUID orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Deze bestelling bestaat niet."));
        return new StatusResposne(order.getStatus());
    }

    public void changeOrderStatus(OrderDeliveredEvent event) {
        Order order = orderRepository.findById(event.orderID())
                .orElseThrow(() -> new OrderNotFoundException("Deze bestelling bestaat niet."));

        order.setStatus(event.status());
        orderRepository.save(order);
    }

    public void cancelOrder(UUID orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Deze bestelling kan niet gevonden worden"));

        if (order.getStatus() != Status.DELIVERED && order.getStatus() != Status.CANCELLED && order.getStatus() != Status.IN_DELIVERY){
            order.setStatus(Status.CANCELLED);
            orderRepository.save(order);

            OrderCancelledEvent event = new OrderCancelledEvent(order.getId(), order.getRecipeNames(), order.getAmoutOfPersons());

            try {
                String json = objectMapper.writeValueAsString(event);

                rabbitTemplate.convertAndSend(
                        RabbitConfig.EXCHANGE,
                        RabbitConfig.ORDER_CANCELLED_KEY,
                        json
                );
            }
            catch (JsonProcessingException e){
                throw new IllegalStateException("Order Cancelled event kon niet aangemaakt worden", e);
            }
        }
    }
}
