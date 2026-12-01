package be.pxl.orderservice.repository;

import be.pxl.orderservice.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    long countByDeliverySlotDeliveryDateAndDeliverySlotStartTimeAndDeliverySlotEndTime(
            LocalDate deliveryDate, LocalTime startTime, LocalTime endTime);
}
