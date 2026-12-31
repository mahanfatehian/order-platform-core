package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ShelfLabelRequest;
import com.orderprocessing.storeservice.dto.ShelfLabelResponse;
import com.orderprocessing.storeservice.service.ShelfLabelService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/shelf-labels")
@PreAuthorize("hasRole('ADMIN')")
public class ShelfLabelAdminController {
    private final ShelfLabelService labels;

    public ShelfLabelAdminController(ShelfLabelService labels) {
        this.labels = labels;
    }

    @GetMapping
    public List<ShelfLabelResponse> list() {
        return labels.list();
    }

    @PutMapping
    public ShelfLabelResponse set(@RequestBody ShelfLabelRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return labels.set(request.productId(), request.label());
    }
}
