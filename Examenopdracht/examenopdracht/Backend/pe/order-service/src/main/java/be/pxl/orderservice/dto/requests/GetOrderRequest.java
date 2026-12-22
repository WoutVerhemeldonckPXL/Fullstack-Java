package be.pxl.orderservice.dto.requests;

import java.util.UUID;

public record GetOrderRequest (UUID orderId) {
}
