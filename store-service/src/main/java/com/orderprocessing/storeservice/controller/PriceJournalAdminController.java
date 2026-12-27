package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.PriceChangeResponse;
import com.orderprocessing.storeservice.service.PriceJournalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/admin/price-journal")
@PreAuthorize("hasRole('ADMIN')")
public class PriceJournalAdminController {
    private final PriceJournalService journal;

    public PriceJournalAdminController(PriceJournalService journal) {
        this.journal = journal;
    }

    @GetMapping
    public List<PriceChangeResponse> list() {
        return journal.list();
    }
}
