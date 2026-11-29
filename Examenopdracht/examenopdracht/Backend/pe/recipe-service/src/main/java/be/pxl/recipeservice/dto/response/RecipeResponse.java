package be.pxl.recipeservice.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RecipeResponse(
        UUID id,
        String name,
        LocalDate date,
        String preparationTime,
        int amountOfPersons,
        List<String> allergens
) {
}
