package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.PaginationLinks;
import com.orderprocessing.webui.dto.StockReceiptView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
@RequestMapping("/admin/inventory/receipts")
@PreAuthorize("hasRole('ADMIN')")
public class InventoryJournalController {
    private static final int PAGE_SIZE = 20;
    private final AuthenticatedPlatformClient client;

    public InventoryJournalController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String receipts(@RequestParam(defaultValue = "0") int page, Model model) {
        int bounded = Math.max(page, 0);
        PageResponse<StockReceiptView> receipts = client.stockReceipts(bounded, PAGE_SIZE);
        if (receipts == null) {
            receipts = PageResponse.empty(bounded, PAGE_SIZE);
        }
        model.addAttribute("receipts", receipts);
        model.addAttribute("receiptPagination",
                PaginationLinks.forPage(receipts, "/admin/inventory/receipts", "page", Map.of()));
        return "admin/inventory/receipts";
    }
}
