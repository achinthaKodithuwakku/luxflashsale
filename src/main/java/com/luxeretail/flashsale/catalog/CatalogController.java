package com.luxeretail.flashsale.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;

@Profile("catalog")
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {
    private final ProductRepository repo;

    // Add a new product or update if SKU already exists
    @PostMapping("/products")
    public Product addProduct(@RequestBody Map<String, Object> payload) {
        String sku = payload.get("sku") != null ? payload.get("sku").toString() : null;
        Product product = (sku != null) ? repo.findBySku(sku).orElse(new Product()) : new Product();

        if (sku != null) {
            product.setSku(sku);
        }
        if (payload.get("name") != null) {
            product.setName(payload.get("name").toString());
        }
        if (payload.get("price") != null) {
            product.setPrice(Double.valueOf(payload.get("price").toString()));
        }
        if (payload.get("flashSaleActive") != null) {
            product.setFlashSaleActive(Boolean.parseBoolean(payload.get("flashSaleActive").toString()));
        }
        return repo.save(product);
    }

    // Update product name, price, or flashSaleActive via PUT
    @PutMapping("/products/{sku}")
    public ResponseEntity<Product> updateProduct(@PathVariable String sku, @RequestBody Map<String, Object> payload) {
        return repo.findBySku(sku)
                .map(product -> {
                    if (payload.get("name") != null) {
                        product.setName(payload.get("name").toString());
                    }
                    if (payload.get("price") != null) {
                        product.setPrice(Double.valueOf(payload.get("price").toString()));
                    }
                    if (payload.get("flashSaleActive") != null) {
                        product.setFlashSaleActive(Boolean.parseBoolean(payload.get("flashSaleActive").toString()));
                    }
                    return ResponseEntity.ok(repo.save(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    @GetMapping("/products/flash")
    public List<Product> getFlashSaleProducts() {
        return repo.findByFlashSaleActiveTrue();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "catalog-service");
    }

    @GetMapping("/products/{sku}")
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku) {
        return repo.findBySku(sku)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}