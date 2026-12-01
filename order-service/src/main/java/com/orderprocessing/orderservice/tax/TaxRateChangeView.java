package com.orderprocessing.orderservice.tax;

import java.time.Instant;
import java.util.UUID;

public record TaxRateChangeView(UUID id, String country, int previousBps, int nextBps, UUID actorUserId, Instant changedAt) {
    static TaxRateChangeView from(TaxRateChange row) {
        return new TaxRateChangeView(row.getId(), row.getCountry(), row.getPreviousBps(), row.getNextBps(),
                row.getActorUserId(), row.getChangedAt());
    }
}
