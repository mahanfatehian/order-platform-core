package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.RestockWatchResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.RestockWatchRecord;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.RestockWatchRepository;
import com.orderprocessing.storeservice.shop.RestockWatch;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A customer watches an out-of-stock product. Watching never receives stock or moves money.
 */
@Service
public class RestockWatchService {
    private final ProductRepository products;
    private final ProductPictureRepository pictures;
    private final InventoryRepository inventory;
    private final RestockWatchRepository watches;

    public RestockWatchService(ProductRepository products, ProductPictureRepository pictures,
                               InventoryRepository inventory, RestockWatchRepository watches) {
        this.products = products;
        this.pictures = pictures;
        this.inventory = inventory;
        this.watches = watches;
    }

    @Transactional
    public RestockWatchResponse watch(UUID userId, UUID productId) {
        if (userId == null) {
            throw new IllegalArgumentException("A restock watch needs a customer");
        }
        Optional<Product> product = productId == null ? Optional.empty() : products.findById(productId);
        if (product.isEmpty()) {
            throw new IllegalArgumentException("That product was not found.");
        }
        boolean pictured = pictures.existsByProductId(productId);
        int available = inventory.findById(productId).map(Inventory::getAvailableQuantity).orElse(0);
        List<String> problems = RestockWatch.canWatch(true, product.get().isActive(), pictured, available);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", problems));
        }
        Optional<RestockWatchRecord> existing = watches.findByUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            return toResponse(existing.get(), product.get(), pictured, available).withoutUser();
        }
        RestockWatchRecord row = new RestockWatchRecord();
        row.setId(UUID.randomUUID());
        row.setUserId(userId);
        row.setProductId(productId);
        row.setCreatedAt(Instant.now());
        watches.save(row);
        return toResponse(row, product.get(), pictured, available).withoutUser();
    }

    @Transactional
    public void remove(UUID userId, UUID productId) {
        if (userId == null || productId == null) {
            return;
        }
        watches.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public List<RestockWatchResponse> mine(UUID userId) {
        if (userId == null) {
            return List.of();
        }
        return map(watches.findByUserIdOrderByCreatedAtDescIdDesc(userId), false);
    }

    @Transactional(readOnly = true)
    public List<RestockWatchResponse> queue() {
        return map(watches.findAllByOrderByCreatedAtAscIdAsc(), true);
    }

    private List<RestockWatchResponse> map(List<RestockWatchRecord> rows, boolean includeUser) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<RestockWatchResponse> result = new ArrayList<>();
        for (RestockWatchRecord row : rows) {
            Optional<Product> product = products.findById(row.getProductId());
            if (product.isEmpty()) {
                continue;
            }
            boolean pictured = pictures.existsByProductId(row.getProductId());
            int available = inventory.findById(row.getProductId()).map(Inventory::getAvailableQuantity).orElse(0);
            RestockWatchResponse response = toResponse(row, product.get(), pictured, available);
            result.add(includeUser ? response : response.withoutUser());
        }
        return result;
    }

    private static RestockWatchResponse toResponse(RestockWatchRecord row, Product product, boolean pictured,
                                                   int available) {
        return new RestockWatchResponse(row.getUserId(), row.getProductId(), product.getName(), product.isActive(),
                pictured, available, row.getCreatedAt());
    }
}
