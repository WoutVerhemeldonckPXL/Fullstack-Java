package be.pxl.orderservice.client;

import be.pxl.orderservice.dto.responses.RecipeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "recipe-service",
        url = "${services.recipe.url}"
)
public interface RecipeClient {
    @GetMapping("/api/recipes/{name}")
    RecipeResponse getRecipe(@PathVariable String name);
}

