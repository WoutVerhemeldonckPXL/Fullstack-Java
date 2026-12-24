package be.pxl.orderservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "orders")
@Getter
@Setter
@RequiredArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    private DeliverySlot deliverySlot;

    private int amoutOfPersons;

    @ElementCollection
    @CollectionTable(name = "order_recipe_names", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "recipe_name", nullable = false)
    private List<String> recipeNames = new ArrayList<>();

    private Status status;

}
