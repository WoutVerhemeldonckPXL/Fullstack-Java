package be.pxl.inventoryservice.dto;

import java.util.UUID;

public record InventoryResponse(UUID id, String recipeName, int availablePortions) {
}
