package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.service.CheckoutSheetService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/admin/checkout-sheets")
public class CheckoutSheetAdminController {
    private final CheckoutSheetService sheets;

    public CheckoutSheetAdminController(CheckoutSheetService sheets) {
        this.sheets = sheets;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<CheckoutSheetResponse> queue() {
        return sheets.adminQueue();
    }
}
