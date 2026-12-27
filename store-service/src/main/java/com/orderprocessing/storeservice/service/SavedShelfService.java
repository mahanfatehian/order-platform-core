package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.SavedProductResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.SavedProduct;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.SavedProductRepository;
import com.orderprocessing.storeservice.shop.SavedShelfRule;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A customer keeps a pictured product for later. Saving never adds it to a cart, moves money, or changes stock.
 */
@Service
public class SavedShelfService {
    private final ProductRepository products;
    private final ProductPictureRepository pictures;
    private final SavedProductRepository saved;
    private final InventoryRepository inventory;

    public SavedShelfService(ProductRepository products, ProductPictureRepository pictures,
                             SavedProductRepository saved, InventoryRepository inventory) {
        this.products = products;
        this.pictures = pictures;
        this.saved = saved;
        this.inventory = inventory;
    }

    @Transactional
    public SavedProductResponse save(UUID userId, UUID productId) {
        Optional<Product> product = productId == null ? Optional.empty() : products.findById(productId);
        boolean found = product.isPresent();
        boolean active = product.map(Product::isActive).orElse(false);
        boolean pictured = found && pictures.existsByProductId(productId);
        List<String> problems = SavedShelfRule.canSave(found, active, pictured);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", problems));
        }
        Optional<SavedProduct> existing = saved.findByUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            return toResponse(existing.get(), product.get(), pictured);
        }
        SavedProduct row = new SavedProduct();
        row.setId(UUID.randomUUID());
        row.setUserId(userId);
        row.setProductId(productId);
        row.setCreatedAt(Instant.now());
        saved.save(row);
        return toResponse(row, product.get(), pictured);
    }

    @Transactional
    public void remove(UUID userId, UUID productId) {
        saved.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public List<SavedProductResponse> list(UUID userId) {
        List<SavedProduct> rows = saved.findByUserIdOrderByCreatedAtDescIdDesc(userId);
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<SavedProductResponse> result = new ArrayList<>();
        for (SavedProduct row : rows) {
            Optional<Product> product = products.findById(row.getProductId());
            if (product.isEmpty()) {
                continue;
            }
            boolean pictured = pictures.existsByProductId(row.getProductId());
            result.add(toResponse(row, product.get(), pictured));
        }
        return result;
    }

    private SavedProductResponse toResponse(SavedProduct row, Product product, boolean pictured) {
        int available = inventory.findById(row.getProductId())
                .map(Inventory::getAvailableQuantity)
                .orElse(0);
        boolean canCart = SavedShelfRule.canCart(product.isActive(), pictured, available);
        return new SavedProductResponse(row.getProductId(), product.getName(), product.getPrice(),
                product.isActive(), pictured, available, row.getCreatedAt(), canCart);
    }
}
