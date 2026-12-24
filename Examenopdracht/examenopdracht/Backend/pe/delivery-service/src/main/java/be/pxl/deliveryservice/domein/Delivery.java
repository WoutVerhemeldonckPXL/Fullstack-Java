package be.pxl.deliveryservice.domein;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private LocalDate deliveryDate;
    private LocalTime startTime;
    private LocalTime endTime;

    @ElementCollection
    @CollectionTable(name = "delivery_order_ids", joinColumns = @JoinColumn(name = "delivery_id"))
    @Column(name = "order_id", nullable = false)
    private List<UUID> orderIds = new ArrayList<>();
}
