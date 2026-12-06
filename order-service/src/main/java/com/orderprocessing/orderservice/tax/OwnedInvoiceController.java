package com.orderprocessing.orderservice.tax;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/invoices/mine")
public class OwnedInvoiceController {
    private final InvoiceCopyService copies;

    public OwnedInvoiceController(InvoiceCopyService copies) {
        this.copies = copies;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public InvoiceCopyPage mine(Jwt jwt) {
        return copies.owned(UUID.fromString(jwt.getClaimAsString("userId")));
    }
}
