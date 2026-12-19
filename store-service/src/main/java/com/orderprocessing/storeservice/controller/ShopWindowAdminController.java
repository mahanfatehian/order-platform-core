package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ShopWindowRequest;
import com.orderprocessing.storeservice.dto.ShopWindowResponse;
import com.orderprocessing.storeservice.service.ShopWindowService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store/admin/window")
@PreAuthorize("hasRole('ADMIN')")
public class ShopWindowAdminController {
    private final ShopWindowService windows;

    public ShopWindowAdminController(ShopWindowService windows) {
        this.windows = windows;
    }

    @GetMapping
    public ShopWindowResponse read() {
        return windows.read();
    }

    @PutMapping
    public ShopWindowResponse replace(@Valid @RequestBody ShopWindowRequest request) {
        return windows.replace(request);
    }
}
