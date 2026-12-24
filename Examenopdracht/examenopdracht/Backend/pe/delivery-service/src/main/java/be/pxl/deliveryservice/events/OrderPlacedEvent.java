package be.pxl.deliveryservice.events;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record OrderPlacedEvent(UUID orderId,
                               LocalDate deliveryDate,
                               LocalTime startTime,
                               LocalTime endTime) {
}
