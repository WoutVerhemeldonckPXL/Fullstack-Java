package be.pxl.orderservice.events;

import java.util.List;
import java.util.UUID;

public record OrderCancelledEvent(UUID orderId, List<String> recipeNames, int amountOfPersons) {}
