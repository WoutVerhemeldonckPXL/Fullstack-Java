package be.pxl.recipeservice.repository;

import be.pxl.recipeservice.domain.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipesRepository extends JpaRepository<Recipe, UUID> {
    List<Recipe> findByDateBetween(LocalDate startDate, LocalDate endDate);

    Optional<Recipe> findRecipeByName(String name);
}
