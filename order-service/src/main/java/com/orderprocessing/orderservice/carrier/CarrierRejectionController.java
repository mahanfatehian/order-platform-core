package com.orderprocessing.orderservice.carrier;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/carrier-rejections")
public class CarrierRejectionController {
    private final CarrierRejectionService rejections;

    public CarrierRejectionController(CarrierRejectionService rejections) {
        this.rejections = rejections;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierRejectionPage latest() {
        return rejections.latest();
    }
}
