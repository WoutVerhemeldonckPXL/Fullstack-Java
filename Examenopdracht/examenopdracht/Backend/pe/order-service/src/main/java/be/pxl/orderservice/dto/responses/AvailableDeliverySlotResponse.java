package be.pxl.orderservice.dto.responses;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableDeliverySlotResponse(
        LocalDate deliveryDate,
        LocalTime startTime,
        LocalTime endTime
) {
}
