package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.dto.request.CreateRecipeRequest;
import be.pxl.recipeservice.dto.response.RecipeResponse;
import be.pxl.recipeservice.repository.RecipesRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class RecipeService {
    private final RecipesRepository recipesRepository;

    public RecipeService(RecipesRepository recipesRepository) {
        this.recipesRepository = recipesRepository;
    }

    public RecipeResponse addRecipe(CreateRecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setName(request.name());
        recipe.setDate(request.date());
        recipe.setPreparationTime(request.preparationTime());
        recipe.setAmountOfPersons(request.amountOfPersons());
        recipe.setAllergens(toAllergens(request.allergens()));
        return toResponse(recipesRepository.save(recipe));
    }

    public List<RecipeResponse> getFromThisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        return recipesRepository.findByDateBetween(monday, monday.plusDays(6))
                .stream().map(this::toResponse).toList();
    }

    public List<RecipeResponse> getAll() {
        return recipesRepository.findAll().stream().map(this::toResponse).toList();
    }

    private List<Allergen> toAllergens(List<String> names) {
        if (names == null) return List.of();
        return names.stream().map(name -> {
            Allergen allergen = new Allergen();
            allergen.setName(name);
            return allergen;
        }).toList();
    }

    private RecipeResponse toResponse(Recipe recipe) {
        List<String> allergens = recipe.getAllergens() == null ? List.of()
                : recipe.getAllergens().stream().map(Allergen::getName).toList();
        return new RecipeResponse(recipe.getId(), recipe.getName(), recipe.getDate(),
                recipe.getPreparationTime(), recipe.getAmountOfPersons(), allergens);
    }
}
