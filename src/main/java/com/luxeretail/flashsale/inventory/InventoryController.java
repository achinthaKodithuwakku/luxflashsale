package com.luxeretail.flashsale.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Profile("inventory")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository repo;

    // Add or overwrite stock levels regardless of whether current stock is null, 0, or >0
    @PostMapping("/stock")
    public InventoryItem addStock(@RequestBody Map<String, Object> payload) {
        String sku = payload.get("sku").toString();
        int stockAmount = Integer.parseInt(payload.get("availableStock").toString());

        InventoryItem item = repo.findBySku(sku).orElse(new InventoryItem());
        item.setSku(sku);
        item.setAvailableStock(stockAmount);
        return repo.save(item);
    }

    // RESTful PUT endpoint to update (or initialize) stock by SKU
    @PutMapping("/{sku}")
    public InventoryItem updateStock(@PathVariable String sku, @RequestBody Map<String, Object> payload) {
        int stockAmount = Integer.parseInt(payload.get("availableStock").toString());

        InventoryItem item = repo.findBySku(sku).orElse(new InventoryItem());
        item.setSku(sku);
        item.setAvailableStock(stockAmount);
        return repo.save(item);
    }

    @GetMapping
    public List<InventoryItem> getAllStock() {
        return repo.findAll();
    }

    @GetMapping("/{sku}")
    public ResponseEntity<InventoryItem> getStockBySku(@PathVariable String sku) {
        return repo.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/deduct")
    public ResponseEntity<InventoryItem> deductStock(@RequestParam String sku, @RequestParam int quantity) {
        return repo.findBySku(sku)
                .map(item -> {
                    if (item.getAvailableStock() < quantity) {
                        return ResponseEntity.badRequest().<InventoryItem>build();
                    }
                    item.setAvailableStock(item.getAvailableStock() - quantity);
                    return ResponseEntity.ok(repo.save(item));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}