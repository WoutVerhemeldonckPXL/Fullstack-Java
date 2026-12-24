package be.pxl.deliveryservice.controller;

import be.pxl.deliveryservice.dto.response.DeliveryResponse;
import be.pxl.deliveryservice.services.DeliveryService;
import jakarta.ws.rs.PATCH;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryService deliveryService;

    @GetMapping("/{deliveryId}")
    public DeliveryResponse getDeliveryById(@PathVariable UUID deliveryId) {
        return deliveryService.getDeliveryById(deliveryId);
    }

    @PatchMapping("/{deliveryId}/orders/{orderId}/delivered")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markOrderDelivered(
            @PathVariable UUID deliveryId,
            @PathVariable UUID orderId
    ) {
        deliveryService.markOrderDelivered(deliveryId, orderId);
    }
}
