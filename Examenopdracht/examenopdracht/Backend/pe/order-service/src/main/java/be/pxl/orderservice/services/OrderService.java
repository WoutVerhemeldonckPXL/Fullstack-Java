package be.pxl.orderservice.services;

import be.pxl.orderservice.client.InventoryClient;
import be.pxl.orderservice.client.RecipeClient;
import be.pxl.orderservice.domain.DeliverySlot;
import be.pxl.orderservice.domain.Order;
import be.pxl.orderservice.domain.Status;
import be.pxl.orderservice.dto.requests.CreateOrderRequest;
import be.pxl.orderservice.dto.requests.ReserveInventoryRequest;
import be.pxl.orderservice.dto.responses.RecipeResponse;
import be.pxl.orderservice.dto.responses.AvailableDeliverySlotResponse;
import be.pxl.orderservice.dto.responses.StatusResposne;
import be.pxl.orderservice.exceptions.DeliverySlotFullException;
import be.pxl.orderservice.exceptions.OrderNotFoundException;
import be.pxl.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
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

        List<UUID> recipeIds = new ArrayList<>();
        for (String recipeName : request.recipeNames()) {
            RecipeResponse recipe = recipeClient.getRecipe(recipeName);
            inventoryClient.reserve(recipeName,
                    new ReserveInventoryRequest(recipeName, request.amountOfPersons()));
            recipeIds.add(recipe.id());
        }

        Order order = new Order();
        order.setRecipeIds(recipeIds);
        order.setAmoutOfPersons(request.amountOfPersons());
        order.setDeliverySlot(slot);
        order.setStatus(Status.PLACED);
        return orderRepository.save(order);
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

}
