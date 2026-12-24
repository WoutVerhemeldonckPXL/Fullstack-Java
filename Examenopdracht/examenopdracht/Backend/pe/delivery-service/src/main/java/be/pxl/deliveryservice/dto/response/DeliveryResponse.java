package be.pxl.deliveryservice.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record DeliveryResponse(
        UUID id,
        LocalDate deliveryDate,
        LocalTime startTime,
        LocalTime endTime,
        List<UUID> orderIds
) {
}
