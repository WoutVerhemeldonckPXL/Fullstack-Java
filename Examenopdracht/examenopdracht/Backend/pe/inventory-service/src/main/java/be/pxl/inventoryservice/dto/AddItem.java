package be.pxl.inventoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AddItem(@NotBlank String name, @Positive int amount) {
}
