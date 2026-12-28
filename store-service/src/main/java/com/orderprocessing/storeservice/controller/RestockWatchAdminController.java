package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.RestockWatchResponse;
import com.orderprocessing.storeservice.service.RestockWatchService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/restock-watches")
@PreAuthorize("hasRole('ADMIN')")
public class RestockWatchAdminController {
    private final RestockWatchService watches;

    public RestockWatchAdminController(RestockWatchService watches) {
        this.watches = watches;
    }

    @GetMapping
    public List<RestockWatchResponse> queue() {
        return watches.queue();
    }
}
