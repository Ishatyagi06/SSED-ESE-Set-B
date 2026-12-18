package edu.lab.food;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MenuController {

  private final List<Map<String, Object>> menu = new CopyOnWriteArrayList<>(List.of(
    Map.of("id", 1, "name", "Margherita Pizza", "price", 249),
    Map.of("id", 2, "name", "Veg Burger", "price", 129),
    Map.of("id", 3, "name", "Pasta Alfredo", "price", 199)
  ));

  @Autowired(required = false)
  private JdbcTemplate jdbcTemplate;

  @GetMapping("/menu")
  public List<Map<String, Object>> menu(@RequestParam(name = "delayMs", defaultValue = "0") long delayMs)
      throws InterruptedException {
    if (delayMs > 0) {
      Thread.sleep(Math.min(delayMs, 5000));
    }
    return menu;
  }

  @PostMapping("/orders")
  public Map<String, Object> order(@RequestBody Map<String, Object> body) {
    String orderId = "FOOD-" + System.currentTimeMillis();
    Object items = body.getOrDefault("items", List.of());
    boolean persisted = persistOrderSafely(orderId, String.valueOf(items));
    return Map.of(
      "message", "Demo order received",
      "orderId", orderId,
      "persistedToDb", persisted,
      "items", items
    );
  }

  private boolean persistOrderSafely(String orderId, String itemsSummary) {
    if (jdbcTemplate == null) {
      return false;
    }
    try {
      jdbcTemplate.execute(
        "CREATE TABLE IF NOT EXISTS demo_orders ("
          + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
          + "order_id VARCHAR(64) NOT NULL, "
          + "items_summary TEXT, "
          + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
      );
      jdbcTemplate.update(
        "INSERT INTO demo_orders (order_id, items_summary) VALUES (?, ?)",
        orderId,
        itemsSummary
      );
      return true;
    } catch (Exception ex) {
      // Keep demo ordering available even if MySQL is still initializing
      return false;
    }
  }

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }
}

@RestController
class HealthController {
  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }
}
