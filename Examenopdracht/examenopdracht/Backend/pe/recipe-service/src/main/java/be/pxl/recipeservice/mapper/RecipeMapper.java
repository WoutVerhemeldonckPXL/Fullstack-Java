package be.pxl.recipeservice.mapper;

import be.pxl.recipeservice.domain.Recipe;
import be.pxl.recipeservice.dto.response.RecipeResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecipeMapper {

    public RecipeResponse toResponse(Recipe recipe) {
        List<String> allergens = recipe.getAllergens() == null
                ? List.of()
                : recipe.getAllergens().stream()
                .map(allergen -> allergen.getName())
                .toList();

        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getDate(),
                recipe.getPreparationTime(),
                recipe.getAmountOfPersons(),
                allergens
        );
    }
}
