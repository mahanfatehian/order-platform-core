package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.ParcelCountRequest;
import com.orderprocessing.orderservice.dto.ParcelCountResponse;
import com.orderprocessing.orderservice.service.ParcelCountService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/warehouse/parcel-counts")
@PreAuthorize("hasRole('WAREHOUSE')")
public class ParcelCountController {
    private final ParcelCountService counts;

    public ParcelCountController(ParcelCountService counts) {
        this.counts = counts;
    }

    @GetMapping
    public List<ParcelCountResponse> list() {
        return counts.list();
    }

    @PostMapping
    public ParcelCountResponse store(@RequestBody ParcelCountRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return counts.store(request.orderId(), request.pieces());
    }
}
