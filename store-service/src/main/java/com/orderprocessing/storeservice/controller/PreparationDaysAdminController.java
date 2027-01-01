package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.PreparationDaysRequest;
import com.orderprocessing.storeservice.dto.PreparationDaysResponse;
import com.orderprocessing.storeservice.service.PreparationDaysService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/preparation-days")
@PreAuthorize("hasRole('ADMIN')")
public class PreparationDaysAdminController {
    private final PreparationDaysService waits;

    public PreparationDaysAdminController(PreparationDaysService waits) {
        this.waits = waits;
    }

    @GetMapping
    public List<PreparationDaysResponse> list() {
        return waits.list();
    }

    @PutMapping
    public PreparationDaysResponse set(@RequestBody PreparationDaysRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return waits.set(request.productId(), request.days());
    }
}
