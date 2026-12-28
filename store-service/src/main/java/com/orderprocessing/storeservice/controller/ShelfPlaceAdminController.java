package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ShelfPlaceRequest;
import com.orderprocessing.storeservice.dto.ShelfPlaceResponse;
import com.orderprocessing.storeservice.service.ShelfPlaceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/shelf-places")
@PreAuthorize("hasRole('ADMIN')")
public class ShelfPlaceAdminController {
    private final ShelfPlaceService places;

    public ShelfPlaceAdminController(ShelfPlaceService places) {
        this.places = places;
    }

    @GetMapping
    public List<ShelfPlaceResponse> list() {
        return places.list();
    }

    @PutMapping
    public ShelfPlaceResponse set(@RequestBody ShelfPlaceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return places.set(request.productId(), request.code());
    }
}
