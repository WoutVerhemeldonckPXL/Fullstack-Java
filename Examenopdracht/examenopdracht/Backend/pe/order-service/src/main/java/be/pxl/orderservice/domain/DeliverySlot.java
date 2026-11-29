package be.pxl.orderservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
public class DeliverySlot {

    @Id
    @GeneratedValue( strategy = GenerationType.UUID)
    private UUID id;

    private LocalDate deliveryDate;

    private LocalTime startTime;

    private LocalTime endTime;
}