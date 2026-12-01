package be.pxl.orderservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;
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

    @NotNull
    @FutureOrPresent
    private LocalDate deliveryDate;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @AssertTrue(message = "De starttijd moet voor de eindtijd liggen")
    public boolean isValidTimeRange() {
        return startTime == null || endTime == null || startTime.isBefore(endTime);
    }
}
