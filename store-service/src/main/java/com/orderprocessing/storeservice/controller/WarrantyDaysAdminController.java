package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.WarrantyDaysRequest;
import com.orderprocessing.storeservice.dto.WarrantyDaysResponse;
import com.orderprocessing.storeservice.service.WarrantyDaysService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/warranties")
@PreAuthorize("hasRole('ADMIN')")
public class WarrantyDaysAdminController {
    private final WarrantyDaysService warranties;

    public WarrantyDaysAdminController(WarrantyDaysService warranties) {
        this.warranties = warranties;
    }

    @GetMapping
    public List<WarrantyDaysResponse> list() {
        return warranties.list();
    }

    @PutMapping
    public WarrantyDaysResponse set(@RequestBody WarrantyDaysRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return warranties.set(request.productId(), request.days());
    }
}
