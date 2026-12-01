package be.pxl.orderservice.dto.requests;

public record ReserveInventoryRequest(String recipeName, int amount) {
}
