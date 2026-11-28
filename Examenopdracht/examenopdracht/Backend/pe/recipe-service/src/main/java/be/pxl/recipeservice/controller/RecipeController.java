package be.pxl.recipeservice.controller;

import be.pxl.recipeservice.dto.request.CreateRecipeRequest;
import be.pxl.recipeservice.dto.response.RecipeResponse;
import be.pxl.recipeservice.service.RecipeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/this-week")
    public List<RecipeResponse> getRecipesFromThisWeek() {
        return recipeService.getFromThisWeek();
    }

    @GetMapping
    public List<RecipeResponse> getAll() {
        return recipeService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeResponse addRecipe(@RequestBody CreateRecipeRequest request) {
        return recipeService.addRecipe(request);
    }
}
