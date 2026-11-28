package be.pxl.recipeservice.dto.request;

import java.time.LocalDate;
import java.util.List;

public record CreateRecipeRequest(
        String name,
        int amountOfPersons,
        String preparationTime,
        LocalDate date,
        List<String> allergens
) {
}
