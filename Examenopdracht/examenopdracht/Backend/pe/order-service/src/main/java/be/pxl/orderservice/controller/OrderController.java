package be.pxl.orderservice.controller;

import be.pxl.orderservice.domain.Order;
import be.pxl.orderservice.dto.requests.CreateOrderRequest;
import be.pxl.orderservice.dto.requests.GetOrderRequest;
import be.pxl.orderservice.dto.responses.AvailableDeliverySlotResponse;
import be.pxl.orderservice.dto.responses.StatusResposne;
import be.pxl.orderservice.services.OrderService;
import jakarta.validation.Valid;
import jakarta.ws.rs.PATCH;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping("/delivery-slots")
    public List<AvailableDeliverySlotResponse> getAvailableDeliverySlots() {
        return orderService.getAvailableDeliverySlots();
    }

    @GetMapping("/status")
    public ResponseEntity<StatusResposne> getOrderStatus (@Valid @RequestBody GetOrderRequest request){
        return ResponseEntity.ok().body(orderService.getOrderStatus(request.orderId()));
    }

    @PatchMapping("/{orderId}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public void cancelOrder (@PathVariable UUID orderId){
        orderService.cancelOrder(orderId);
    }
}
