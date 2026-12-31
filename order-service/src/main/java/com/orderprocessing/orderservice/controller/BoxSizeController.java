package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.BoxSizeRequest;
import com.orderprocessing.orderservice.dto.BoxSizeResponse;
import com.orderprocessing.orderservice.service.BoxSizeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/warehouse/box-sizes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class BoxSizeController {
    private final BoxSizeService sizes;

    public BoxSizeController(BoxSizeService sizes) {
        this.sizes = sizes;
    }

    @GetMapping
    public List<BoxSizeResponse> list() {
        return sizes.list();
    }

    @PostMapping
    public BoxSizeResponse store(@RequestBody BoxSizeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return sizes.store(request.orderId(), request.boxSize());
    }
}
