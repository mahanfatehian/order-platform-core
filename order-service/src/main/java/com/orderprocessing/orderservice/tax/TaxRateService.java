package com.orderprocessing.orderservice.tax;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TaxRateService {
    private final TaxRateRepository rates;
    private final TaxRateChangeRepository changes;

    public TaxRateService(TaxRateRepository rates, TaxRateChangeRepository changes) {
        this.rates = rates;
        this.changes = changes;
    }

    @Transactional(readOnly = true)
    public TaxTable current() {
        return rates.findById(TaxTable.COUNTRY)
                .map(row -> new TaxTable(row.getRateBps()))
                .orElseGet(TaxTable::none);
    }

    @Transactional(readOnly = true)
    public List<TaxRateChangeView> history() {
        List<TaxRateChange> rows = changes.findByCountryOrderByChangedAtDescIdDesc(TaxTable.COUNTRY);
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        return rows.stream().map(TaxRateChangeView::from).toList();
    }

    @Transactional
    public TaxTable setIranRate(int rateBps) {
        return setIranRate(rateBps, null);
    }

    @Transactional
    public TaxTable setIranRate(int rateBps, UUID actorUserId) {
        TaxTable checked = new TaxTable(rateBps);
        int previous = current().rateBps();
        if (previous == checked.rateBps()) {
            return checked;
        }
        TaxRate row = rates.findById(TaxTable.COUNTRY).orElseGet(TaxRate::new);
        row.setCountry(TaxTable.COUNTRY);
        row.setRateBps(checked.rateBps());
        rates.save(row);
        TaxRateChange change = new TaxRateChange();
        change.setId(UUID.randomUUID());
        change.setCountry(TaxTable.COUNTRY);
        change.setPreviousBps(previous);
        change.setNextBps(checked.rateBps());
        change.setActorUserId(actorUserId);
        change.setChangedAt(Instant.now());
        changes.save(change);
        return checked;
    }
}
