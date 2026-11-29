package be.pxl.recipeservice.service;

import be.pxl.recipeservice.domain.Allergen;
import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.dto.request.CreateRecipeRequest;
import be.pxl.recipeservice.dto.response.RecipeResponse;
import be.pxl.recipeservice.exceptions.RecipeNotFoundException;
import be.pxl.recipeservice.mapper.RecipeMapper;
import be.pxl.recipeservice.repository.RecipesRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class RecipeService {
    private final RecipesRepository recipesRepository;
    private final RecipeMapper recipeMapper;

    public RecipeService(RecipesRepository recipesRepository, RecipeMapper recipeMapper) {
        this.recipesRepository = recipesRepository;
        this.recipeMapper = recipeMapper;
    }

    public RecipeResponse addRecipe(CreateRecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setName(request.name());
        recipe.setDate(request.date());
        recipe.setPreparationTime(request.preparationTime());
        recipe.setAmountOfPersons(request.amountOfPersons());
        recipe.setAllergens(toAllergens(request.allergens()));
        return recipeMapper.toResponse(recipesRepository.save(recipe));
    }

    public List<RecipeResponse> getFromThisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        return recipesRepository.findByDateBetween(monday, monday.plusDays(6))
                .stream().map(recipeMapper::toResponse).toList();
    }

    public List<RecipeResponse> getAll() {
        return recipesRepository.findAll().stream().map(recipeMapper::toResponse).toList();
    }

    private List<Allergen> toAllergens(List<String> names) {
        if (names == null) return List.of();
        return names.stream().map(name -> {
            Allergen allergen = new Allergen();
            allergen.setName(name);
            return allergen;
        }).toList();
    }

    public RecipeResponse getRecipeByName(String recipeName) {
        Recipe recipe = recipesRepository.findRecipeByName(recipeName)
                .orElseThrow(() -> new RecipeNotFoundException("This recipe doesn't exist"));

        return recipeMapper.toResponse(recipe);
    }
}
