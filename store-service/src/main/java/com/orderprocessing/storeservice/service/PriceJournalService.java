package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PriceChangeResponse;
import com.orderprocessing.storeservice.repository.PriceChangeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reads recorded product price changes newest first. Reading does not change the live price or the stock.
 */
@Service
public class PriceJournalService {
    private final PriceChangeRepository changes;

    public PriceJournalService(PriceChangeRepository changes) {
        this.changes = changes;
    }

    @Transactional(readOnly = true)
    public List<PriceChangeResponse> list() {
        return changes.findAllByOrderByChangedAtDescIdDesc().stream()
                .map(PriceChangeResponse::from)
                .toList();
    }
}
