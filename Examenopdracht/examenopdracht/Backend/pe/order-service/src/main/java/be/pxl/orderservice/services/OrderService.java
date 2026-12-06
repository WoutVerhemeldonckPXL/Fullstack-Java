package be.pxl.orderservice.services;

import be.pxl.orderservice.client.InventoryClient;
import be.pxl.orderservice.client.RecipeClient;
import be.pxl.orderservice.domain.DeliverySlot;
import be.pxl.orderservice.domain.Order;
import be.pxl.orderservice.domain.Status;
import be.pxl.orderservice.dto.requests.CreateOrderRequest;
import be.pxl.orderservice.dto.requests.ReserveInventoryRequest;
import be.pxl.orderservice.dto.responses.RecipeResponse;
import be.pxl.orderservice.exceptions.DeliverySlotFullException;
import be.pxl.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final RecipeClient recipeClient;
    private final InventoryClient inventoryClient;

    @Value("${order.delivery-slot.max-orders:10}")
    private int maxOrdersPerSlot;

    public Order placeOrder(CreateOrderRequest request) {
        RecipeResponse recipe = recipeClient.getRecipe(request.recipeName());
        DeliverySlot slot = request.deliverySlot();
        long ordersInSlot = orderRepository
                .countByDeliverySlotDeliveryDateAndDeliverySlotStartTimeAndDeliverySlotEndTime(
                        slot.getDeliveryDate(), slot.getStartTime(), slot.getEndTime());
        if (ordersInSlot >= maxOrdersPerSlot) {
            throw new DeliverySlotFullException("Dit delivery slot is vol");
        }

        inventoryClient.reserve(request.recipeName(),
                new ReserveInventoryRequest(request.recipeName(), request.amountOfPersons()));

        Order order = new Order();
        order.setRecipeId(recipe.id());
        order.setAmoutOfPersons(request.amountOfPersons());
        order.setDeliverySlot(slot);
        order.setStatus(Status.PLACED);
        return orderRepository.save(order);
    }

}
