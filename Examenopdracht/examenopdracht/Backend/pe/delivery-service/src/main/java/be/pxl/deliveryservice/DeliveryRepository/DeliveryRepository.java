package be.pxl.deliveryservice.DeliveryRepository;

import be.pxl.deliveryservice.domein.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {
    @Query("""
            select d from Delivery d
            where d.deliveryDate = :deliveryDate
              and d.startTime = :startTime
              and d.endTime = :endTime
              and (:orderId member of d.orderIds or size(d.orderIds) < :maxOrders)
            """)
    Optional<Delivery> findAvailableForSlot(
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("orderId") UUID orderId,
            @Param("maxOrders") int maxOrders
    );
}
