package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.WarrantyDaysResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.WarrantyDaysRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.WarrantyDaysRepository;
import com.orderprocessing.storeservice.shop.WarrantyDays;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores warranty days beside a product. Price and stock are never written.
 */
@Service
public class WarrantyDaysService {
    private final ProductRepository products;
    private final WarrantyDaysRepository warranties;

    public WarrantyDaysService(ProductRepository products, WarrantyDaysRepository warranties) {
        this.products = products;
        this.warranties = warranties;
    }

    @Transactional
    public WarrantyDaysResponse set(UUID productId, String days) {
        Product product = requireProduct(productId);
        int cleaned = WarrantyDays.clean(days);
        Optional<WarrantyDaysRecord> existing = warranties.findById(productId);
        if (existing.isPresent() && existing.get().getDays() == cleaned) {
            return new WarrantyDaysResponse(productId, existing.get().getDays(), WarrantyDays.shown(product.isActive()));
        }
        WarrantyDaysRecord row = existing.orElseGet(WarrantyDaysRecord::new);
        row.setProductId(productId);
        row.setDays(cleaned);
        row.setUpdatedAt(Instant.now());
        warranties.save(row);
        return new WarrantyDaysResponse(productId, row.getDays(), WarrantyDays.shown(product.isActive()));
    }

    @Transactional(readOnly = true)
    public List<WarrantyDaysResponse> list() {
        List<WarrantyDaysRecord> rows = warranties.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<WarrantyDaysResponse> result = new ArrayList<>();
        for (WarrantyDaysRecord row : rows) {
            products.findById(row.getProductId()).ifPresent(product -> result.add(
                    new WarrantyDaysResponse(row.getProductId(), row.getDays(), WarrantyDays.shown(product.isActive()))));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public WarrantyDaysResponse publicRead(UUID productId) {
        if (productId == null) {
            return new WarrantyDaysResponse(null, 0, false);
        }
        Optional<Product> product = products.findById(productId);
        if (product.isEmpty() || !WarrantyDays.shown(product.get().isActive())) {
            return new WarrantyDaysResponse(productId, 0, false);
        }
        int days = warranties.findById(productId).map(WarrantyDaysRecord::getDays).orElse(0);
        return new WarrantyDaysResponse(productId, days, true);
    }

    private Product requireProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("That product was not found."));
    }
}
