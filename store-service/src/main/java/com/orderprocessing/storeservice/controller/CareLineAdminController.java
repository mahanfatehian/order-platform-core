package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.CareLineRequest;
import com.orderprocessing.storeservice.dto.CareLineResponse;
import com.orderprocessing.storeservice.service.CareLineService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/store/admin/care-lines")
@PreAuthorize("hasRole('ADMIN')")
public class CareLineAdminController {
    private final CareLineService lines;

    public CareLineAdminController(CareLineService lines) {
        this.lines = lines;
    }

    @GetMapping("/{productId}")
    public CareLineResponse read(@PathVariable UUID productId) {
        return lines.read(productId);
    }

    @PutMapping
    public CareLineResponse set(@RequestBody CareLineRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That product was not found.");
        }
        return lines.set(request.productId(), request.line());
    }
}
