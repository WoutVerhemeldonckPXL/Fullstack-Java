package be.pxl.inventoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateInventoryRequest(
        @NotBlank String recipeName,
        @Positive int availablePortions) {
}
