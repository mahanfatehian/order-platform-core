package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ReorderPointRequest;
import com.orderprocessing.storeservice.dto.ReorderPointResponse;
import com.orderprocessing.storeservice.service.ReorderPointService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/reorder-points")
@PreAuthorize("hasRole('ADMIN')")
public class ReorderPointAdminController {
    private final ReorderPointService points;

    public ReorderPointAdminController(ReorderPointService points) {
        this.points = points;
    }

    @GetMapping
    public List<ReorderPointResponse> shortList() {
        return points.shortList();
    }

    @PutMapping
    public ReorderPointResponse set(@RequestBody ReorderPointRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return points.set(request.productId(), request.units());
    }
}
