package dev.java10x.MagicFridgeAI.service;

import dev.java10x.MagicFridgeAI.model.FoodItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatGptService {

  private final WebClient webClient;

  @Value("${api.key}")
  private String apiKey;

  public ChatGptService(WebClient webClient) {
    this.webClient = webClient;
  }

  public Mono<String> generateRecipe(List<FoodItem> foodItems) {

    String food = foodItems.stream()
        .map(item -> String.format("%s (%s) - Quantity: %d, Validity: %s", item.getName(), item.getQuantity(), item.getValidity()))
        .collect(Collectors.joining("\n"));

    String prompt = "Based on my database, make a recipe with the following items: " + food;

    Map<String, Object> requestBody = Map.of(
        "model", "gpt-4o-mini",
        "messages", List.of(
            Map.of("role", "system", "content", "You are a recipe creating wizard"),
            Map.of("role", "user", "content", prompt)
        )
    );

    return webClient.post()
        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
        .bodyValue(requestBody)
        .retrieve()
        .bodyToMono(Map.class)
        .map(response -> {
          var choices = (List<Map<String, Object>>) response.get("choices");
          if (choices != null && !choices.isEmpty()) {
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return message.get("content").toString();
          }
          return "No revenue was generated";
        });

  }
}
