package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PageResponse;
import com.orderprocessing.storeservice.dto.ProductDTO;
import com.orderprocessing.storeservice.dto.PublicProductResponse;
import com.orderprocessing.storeservice.dto.PublicShelfResponse;
import com.orderprocessing.storeservice.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PublicShelfService {
    static final int PAGE_SIZE = 48;

    private final ProductService products;
    private final CategoryService categories;
    private final ShopWindowService window;

    public PublicShelfService(ProductService products, CategoryService categories, ShopWindowService window) {
        this.products = products;
        this.categories = categories;
        this.window = window;
    }

    @Transactional(readOnly = true)
    public PublicShelfResponse shelf(String query, String category, boolean inStock) {
        String wanted = category == null ? "" : category.trim();
        PageResponse<ProductDTO> page = products.getCatalog(
                query == null ? "" : query,
                inStock,
                PageRequest.of(0, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))));
        List<PublicProductResponse> shown = page.content().stream()
                .filter(product -> product.isActive())
                .filter(product -> wanted.isEmpty() || wanted.equalsIgnoreCase(product.getCategory()))
                .map(this::publish)
                .sorted(Comparator.comparing(PublicProductResponse::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
        List<String> names = categories.list().stream().map(row -> row.getName()).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        return new PublicShelfResponse(window.read(), names, shown, page.totalElements() > PAGE_SIZE);
    }

    @Transactional(readOnly = true)
    public PublicProductResponse product(UUID id) {
        ProductDTO product = products.getCatalogProduct(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product not found");
        }
        return publish(product);
    }

    private PublicProductResponse publish(ProductDTO product) {
        return new PublicProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription() == null ? "" : product.getDescription(),
                product.getPrice(),
                product.getCategory() == null ? "" : product.getCategory(),
                product.getCategoryId(),
                product.getPictureId(),
                product.getAvailableQuantity());
    }

    static String fold(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
