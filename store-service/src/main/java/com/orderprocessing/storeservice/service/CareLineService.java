package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.CareLineResponse;
import com.orderprocessing.storeservice.model.CareLineRecord;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.repository.CareLineRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.shop.CareLine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores how to keep a product. Writing or reading a care line never changes its price.
 */
@Service
public class CareLineService {
    private final ProductRepository products;
    private final ProductPictureRepository pictures;
    private final CareLineRepository lines;

    public CareLineService(ProductRepository products, ProductPictureRepository pictures, CareLineRepository lines) {
        this.products = products;
        this.pictures = pictures;
        this.lines = lines;
    }

    @Transactional
    public CareLineResponse set(UUID productId, String text) {
        if (productId == null || products.findById(productId).isEmpty()) {
            throw new IllegalArgumentException("That product was not found.");
        }
        String cleaned = CareLine.clean(text);
        Optional<CareLineRecord> existing = lines.findById(productId);
        if (cleaned.isEmpty()) {
            existing.ifPresent(lines::delete);
            return new CareLineResponse(productId, "");
        }
        if (existing.isPresent() && cleaned.equals(existing.get().getLine())) {
            return new CareLineResponse(productId, existing.get().getLine());
        }
        CareLineRecord row = existing.orElseGet(CareLineRecord::new);
        row.setProductId(productId);
        row.setLine(cleaned);
        row.setUpdatedAt(Instant.now());
        lines.save(row);
        return new CareLineResponse(productId, row.getLine());
    }

    @Transactional(readOnly = true)
    public CareLineResponse read(UUID productId) {
        if (productId == null) {
            return new CareLineResponse(null, "");
        }
        String line = lines.findById(productId).map(CareLineRecord::getLine).orElse("");
        return new CareLineResponse(productId, line);
    }

    @Transactional(readOnly = true)
    public CareLineResponse publicRead(UUID productId) {
        if (productId == null) {
            return new CareLineResponse(null, "");
        }
        Optional<Product> product = products.findById(productId);
        if (product.isEmpty() || !product.get().isActive() || !pictures.existsByProductId(productId)) {
            return new CareLineResponse(productId, "");
        }
        return read(productId);
    }
}
