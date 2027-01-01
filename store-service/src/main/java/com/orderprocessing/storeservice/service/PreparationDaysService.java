package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PreparationDaysResponse;
import com.orderprocessing.storeservice.model.PreparationDaysRecord;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.repository.PreparationDaysRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.shop.PreparationDays;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores preparation days beside a product. Price and stock are never written.
 */
@Service
public class PreparationDaysService {
    private final ProductRepository products;
    private final PreparationDaysRepository waits;

    public PreparationDaysService(ProductRepository products, PreparationDaysRepository waits) {
        this.products = products;
        this.waits = waits;
    }

    @Transactional
    public PreparationDaysResponse set(UUID productId, String days) {
        Product product = requireProduct(productId);
        int cleaned = PreparationDays.clean(days);
        Optional<PreparationDaysRecord> existing = waits.findById(productId);
        if (existing.isPresent() && existing.get().getDays() == cleaned) {
            return new PreparationDaysResponse(productId, existing.get().getDays(), PreparationDays.shown(product.isActive()));
        }
        PreparationDaysRecord row = existing.orElseGet(PreparationDaysRecord::new);
        row.setProductId(productId);
        row.setDays(cleaned);
        row.setUpdatedAt(Instant.now());
        waits.save(row);
        return new PreparationDaysResponse(productId, row.getDays(), PreparationDays.shown(product.isActive()));
    }

    @Transactional(readOnly = true)
    public List<PreparationDaysResponse> list() {
        List<PreparationDaysRecord> rows = waits.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<PreparationDaysResponse> result = new ArrayList<>();
        for (PreparationDaysRecord row : rows) {
            products.findById(row.getProductId()).ifPresent(product -> result.add(
                    new PreparationDaysResponse(row.getProductId(), row.getDays(), PreparationDays.shown(product.isActive()))));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public PreparationDaysResponse publicRead(UUID productId) {
        if (productId == null) {
            return new PreparationDaysResponse(null, 0, false);
        }
        Optional<Product> product = products.findById(productId);
        if (product.isEmpty() || !PreparationDays.shown(product.get().isActive())) {
            return new PreparationDaysResponse(productId, 0, false);
        }
        int days = waits.findById(productId).map(PreparationDaysRecord::getDays).orElse(0);
        return new PreparationDaysResponse(productId, days, true);
    }

    private Product requireProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("That product was not found."));
    }
}
