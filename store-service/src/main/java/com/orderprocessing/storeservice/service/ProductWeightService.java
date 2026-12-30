package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ProductWeightResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ProductWeightRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ProductWeightRepository;
import com.orderprocessing.storeservice.shop.ProductWeight;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores a product weight in grams. Price and stock are never written.
 */
@Service
public class ProductWeightService {
    private final ProductRepository products;
    private final ProductWeightRepository weights;

    public ProductWeightService(ProductRepository products, ProductWeightRepository weights) {
        this.products = products;
        this.weights = weights;
    }

    @Transactional
    public ProductWeightResponse set(UUID productId, String grams) {
        Product product = requireProduct(productId);
        int cleaned = ProductWeight.clean(grams);
        Optional<ProductWeightRecord> existing = weights.findById(productId);
        if (existing.isPresent() && existing.get().getGrams() == cleaned) {
            return new ProductWeightResponse(productId, existing.get().getGrams(), ProductWeight.shown(product.isActive()));
        }
        ProductWeightRecord row = existing.orElseGet(ProductWeightRecord::new);
        row.setProductId(productId);
        row.setGrams(cleaned);
        row.setUpdatedAt(Instant.now());
        weights.save(row);
        return new ProductWeightResponse(productId, row.getGrams(), ProductWeight.shown(product.isActive()));
    }

    @Transactional(readOnly = true)
    public List<ProductWeightResponse> list() {
        List<ProductWeightRecord> rows = weights.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<ProductWeightResponse> result = new ArrayList<>();
        for (ProductWeightRecord row : rows) {
            products.findById(row.getProductId()).ifPresent(product -> result.add(
                    new ProductWeightResponse(row.getProductId(), row.getGrams(), ProductWeight.shown(product.isActive()))));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public ProductWeightResponse publicRead(UUID productId) {
        if (productId == null) {
            return new ProductWeightResponse(null, 0, false);
        }
        Optional<Product> product = products.findById(productId);
        if (product.isEmpty() || !ProductWeight.shown(product.get().isActive())) {
            return new ProductWeightResponse(productId, 0, false);
        }
        int grams = weights.findById(productId).map(ProductWeightRecord::getGrams).orElse(0);
        return new ProductWeightResponse(productId, grams, true);
    }

    private Product requireProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("That product was not found."));
    }
}
