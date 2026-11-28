package be.pxl.recipeservice.domain;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

@Entity
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    private LocalDate date;

    private String preparationTime;

    private int amountOfPersons;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Allergen> allergens;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getPreparationTime() { return preparationTime; }
    public void setPreparationTime(String preparationTime) { this.preparationTime = preparationTime; }
    public int getAmountOfPersons() { return amountOfPersons; }
    public void setAmountOfPersons(int amountOfPersons) { this.amountOfPersons = amountOfPersons; }
    public List<Allergen> getAllergens() { return allergens; }
    public void setAllergens(List<Allergen> allergens) { this.allergens = allergens; }
}
