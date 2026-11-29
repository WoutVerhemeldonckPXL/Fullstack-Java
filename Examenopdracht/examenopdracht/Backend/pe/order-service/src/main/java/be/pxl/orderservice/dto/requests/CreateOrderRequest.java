package be.pxl.orderservice.dto.requests;

import be.pxl.orderservice.domain.DeliverySlot;

public record CreateOrderRequest (
        String recipeName,
        int amountOfPersons,
        DeliverySlot deliverySlot) {
}
