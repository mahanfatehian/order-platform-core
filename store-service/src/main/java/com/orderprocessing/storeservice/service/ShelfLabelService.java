package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShelfLabelResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ShelfLabelRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ShelfLabelRepository;
import com.orderprocessing.storeservice.shop.ShelfLabel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores a shelf label beside a product. Price and stock are never written.
 */
@Service
public class ShelfLabelService {
    private final ProductRepository products;
    private final ShelfLabelRepository labels;

    public ShelfLabelService(ProductRepository products, ShelfLabelRepository labels) {
        this.products = products;
        this.labels = labels;
    }

    @Transactional
    public ShelfLabelResponse set(UUID productId, String label) {
        Product product = requireProduct(productId);
        String cleaned = ShelfLabel.clean(label);
        Optional<ShelfLabelRecord> existing = labels.findById(productId);
        if (existing.isPresent() && cleaned.equals(existing.get().getLabel())) {
            return new ShelfLabelResponse(productId, existing.get().getLabel(), ShelfLabel.shown(product.isActive()));
        }
        ShelfLabelRecord row = existing.orElseGet(ShelfLabelRecord::new);
        row.setProductId(productId);
        row.setLabel(cleaned);
        row.setUpdatedAt(Instant.now());
        labels.save(row);
        return new ShelfLabelResponse(productId, row.getLabel(), ShelfLabel.shown(product.isActive()));
    }

    @Transactional(readOnly = true)
    public List<ShelfLabelResponse> list() {
        List<ShelfLabelRecord> rows = labels.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<ShelfLabelResponse> result = new ArrayList<>();
        for (ShelfLabelRecord row : rows) {
            products.findById(row.getProductId()).ifPresent(product -> result.add(
                    new ShelfLabelResponse(row.getProductId(), row.getLabel(), ShelfLabel.shown(product.isActive()))));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public ShelfLabelResponse publicRead(UUID productId) {
        if (productId == null) {
            return new ShelfLabelResponse(null, "", false);
        }
        Optional<Product> product = products.findById(productId);
        if (product.isEmpty() || !ShelfLabel.shown(product.get().isActive())) {
            return new ShelfLabelResponse(productId, "", false);
        }
        String label = labels.findById(productId).map(ShelfLabelRecord::getLabel).orElse("");
        return new ShelfLabelResponse(productId, label, true);
    }

    private Product requireProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("That product was not found."));
    }
}
