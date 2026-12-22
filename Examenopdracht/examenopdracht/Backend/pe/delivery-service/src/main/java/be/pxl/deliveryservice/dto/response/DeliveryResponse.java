package be.pxl.deliveryservice.dto.response;

import java.util.List;

public record DeliveryResponse(List<Order> orders) {
}
