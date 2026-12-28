package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShelfPlaceResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ShelfPlaceRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ShelfPlaceRepository;
import com.orderprocessing.storeservice.shop.ShelfPlace;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores the bin a product sits in. Setting or reading a place never changes quantity.
 */
@Service
public class ShelfPlaceService {
    private final ProductRepository products;
    private final ShelfPlaceRepository places;

    public ShelfPlaceService(ProductRepository products, ShelfPlaceRepository places) {
        this.products = products;
        this.places = places;
    }

    @Transactional
    public ShelfPlaceResponse set(UUID productId, String code) {
        Product product = productId == null ? null : products.findById(productId).orElse(null);
        if (product == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        String cleaned = ShelfPlace.clean(code);
        Optional<ShelfPlaceRecord> existing = places.findById(productId);
        if (existing.isPresent() && cleaned.equals(existing.get().getCode())) {
            return toResponse(existing.get(), product);
        }
        ShelfPlaceRecord row = existing.orElseGet(ShelfPlaceRecord::new);
        row.setProductId(productId);
        row.setCode(cleaned);
        row.setUpdatedAt(Instant.now());
        places.save(row);
        return toResponse(row, product);
    }

    @Transactional(readOnly = true)
    public List<ShelfPlaceResponse> list() {
        List<ShelfPlaceRecord> rows = places.findAllByOrderByUpdatedAtDescProductIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<ShelfPlaceResponse> result = new ArrayList<>();
        for (ShelfPlaceRecord row : rows) {
            products.findById(row.getProductId()).ifPresent(product -> result.add(toResponse(row, product)));
        }
        return result;
    }

    private static ShelfPlaceResponse toResponse(ShelfPlaceRecord row, Product product) {
        return new ShelfPlaceResponse(row.getProductId(), product.getName(), row.getCode(), row.getUpdatedAt());
    }
}
