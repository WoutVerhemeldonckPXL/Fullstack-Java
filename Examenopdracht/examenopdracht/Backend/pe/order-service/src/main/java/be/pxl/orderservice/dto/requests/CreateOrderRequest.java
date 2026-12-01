package be.pxl.orderservice.dto.requests;

import be.pxl.orderservice.domain.DeliverySlot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest (
        @NotBlank
        String recipeName,
        @Positive
        int amountOfPersons,
        @NotNull @Valid
        DeliverySlot deliverySlot) {
}
