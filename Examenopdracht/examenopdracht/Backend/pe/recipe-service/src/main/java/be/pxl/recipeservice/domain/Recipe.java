package be.pxl.recipeservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true)
    private String name;

    private LocalDate date;

    private String preparationTime;

    private int amountOfPersons;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Allergen> allergens;

}
