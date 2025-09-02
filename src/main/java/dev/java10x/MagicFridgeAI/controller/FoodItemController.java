package dev.java10x.MagicFridgeAI.controller;

import dev.java10x.MagicFridgeAI.model.FoodItem;
import dev.java10x.MagicFridgeAI.service.FoodItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/food")
public class FoodItemController {

  private FoodItemService service;

  public FoodItemController(FoodItemService foodItemService) {
    this.service = foodItemService;
  }

  @PostMapping
  public ResponseEntity<FoodItem> create(@RequestBody FoodItem foodItem) {
    FoodItem save = service.create(foodItem);
    return ResponseEntity.ok(save);
  }

  @GetMapping
  public ResponseEntity<List<FoodItem>> list() {
    List<FoodItem> list = service.list();
    return ResponseEntity.ok(list);
  }

  @PutMapping("/{id}")
  public ResponseEntity<FoodItem> updateItem(@PathVariable Long id, @RequestBody FoodItem foodItem) {
    return service.findItemById(id)
        .map(existingItem -> {
          foodItem.setId(existingItem.getId());
          FoodItem updatedItem = service.updateItem(foodItem);
          return ResponseEntity.ok(updatedItem);
        })
        .orElse(ResponseEntity.notFound().build());

  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
    service.deleteItem(id);
    return ResponseEntity.noContent().build();
  }
}
