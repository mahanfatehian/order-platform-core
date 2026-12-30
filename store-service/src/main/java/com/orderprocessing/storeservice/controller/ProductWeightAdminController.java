package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ProductWeightRequest;
import com.orderprocessing.storeservice.dto.ProductWeightResponse;
import com.orderprocessing.storeservice.service.ProductWeightService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/weights")
@PreAuthorize("hasRole('ADMIN')")
public class ProductWeightAdminController {
    private final ProductWeightService weights;

    public ProductWeightAdminController(ProductWeightService weights) {
        this.weights = weights;
    }

    @GetMapping
    public List<ProductWeightResponse> list() {
        return weights.list();
    }

    @PutMapping
    public ProductWeightResponse set(@RequestBody ProductWeightRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return weights.set(request.productId(), request.grams());
    }
}
