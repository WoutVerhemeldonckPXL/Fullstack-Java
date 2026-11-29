package be.pxl.orderservice.services;

import be.pxl.orderservice.client.RecipeClient;
import be.pxl.orderservice.domain.DeliverySlot;
import be.pxl.orderservice.domain.Order;
import be.pxl.orderservice.dto.requests.CreateOrderRequest;
import be.pxl.orderservice.dto.responses.RecipeResponse;
import be.pxl.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RecipeClient recipeClient;

    public void placeOrder(CreateOrderRequest request){
        //TODO check of er nog op voorraad is en of het tijdslot nog past

        Order order = new Order();
        RecipeResponse recipeResponse = recipeClient.getRecipe(request.recipeName());

        orderRepository.save(order);

    }
}
