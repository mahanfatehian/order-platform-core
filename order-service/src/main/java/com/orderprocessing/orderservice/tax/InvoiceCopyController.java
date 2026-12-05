package com.orderprocessing.orderservice.tax;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/invoice-copies")
public class InvoiceCopyController {
    private final InvoiceCopyService copies;

    public InvoiceCopyController(InvoiceCopyService copies) {
        this.copies = copies;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public InvoiceCopyPage latest() {
        return copies.latest();
    }
}
