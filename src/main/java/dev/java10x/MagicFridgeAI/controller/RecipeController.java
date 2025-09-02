package dev.java10x.MagicFridgeAI.controller;

import dev.java10x.MagicFridgeAI.model.FoodItem;
import dev.java10x.MagicFridgeAI.service.ChatGptService;
import dev.java10x.MagicFridgeAI.service.FoodItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class RecipeController {

  private FoodItemService foodItemService;
  private ChatGptService service;

  public RecipeController(FoodItemService foodItemService, ChatGptService service) {
    this.foodItemService = foodItemService;
    this.service = service;
  }

  @GetMapping("/generate")
  public Mono<ResponseEntity<String>> generateRecipe() {
    List<FoodItem> foodItems = foodItemService.list();
    return service.generateRecipe(foodItems)
        .map(recipe -> ResponseEntity.ok(recipe))
        .defaultIfEmpty(ResponseEntity.noContent().build());
  }
}
