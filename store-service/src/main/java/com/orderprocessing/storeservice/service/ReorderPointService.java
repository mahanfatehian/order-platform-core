package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ReorderPointResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.ReorderPointRecord;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ReorderPointRepository;
import com.orderprocessing.storeservice.shop.ReorderPoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores a reorder point and lists products at or below it. Inventory is only read.
 */
@Service
public class ReorderPointService {
    private final ProductRepository products;
    private final InventoryRepository inventory;
    private final ReorderPointRepository points;

    public ReorderPointService(ProductRepository products, InventoryRepository inventory, ReorderPointRepository points) {
        this.products = products;
        this.inventory = inventory;
        this.points = points;
    }

    @Transactional
    public ReorderPointResponse set(UUID productId, String units) {
        if (productId == null || products.findById(productId).isEmpty()) {
            throw new IllegalArgumentException("That product was not found.");
        }
        int cleaned = ReorderPoint.clean(units);
        Optional<ReorderPointRecord> existing = points.findById(productId);
        if (existing.isPresent() && existing.get().getUnits() == cleaned) {
            return toResponse(existing.get(), null);
        }
        ReorderPointRecord row = existing.orElseGet(ReorderPointRecord::new);
        row.setProductId(productId);
        row.setUnits(cleaned);
        row.setUpdatedAt(Instant.now());
        points.save(row);
        return toResponse(row, null);
    }

    @Transactional(readOnly = true)
    public List<ReorderPointResponse> shortList() {
        List<ReorderPointRecord> rows = points.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<ReorderPointResponse> result = new ArrayList<>();
        for (ReorderPointRecord row : rows) {
            inventory.findById(row.getProductId()).ifPresent(stock -> {
                int available = stock.getAvailableQuantity();
                if (ReorderPoint.shortOf(available, row.getUnits())) {
                    result.add(toResponse(row, available));
                }
            });
        }
        return result;
    }

    private static ReorderPointResponse toResponse(ReorderPointRecord row, Integer available) {
        return new ReorderPointResponse(row.getProductId(), row.getUnits(), available, row.getUpdatedAt());
    }
}
