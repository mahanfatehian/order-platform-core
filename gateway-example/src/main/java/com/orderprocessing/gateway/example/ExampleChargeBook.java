package com.orderprocessing.gateway.example;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers the frozen rial amount for one intent. A second success does not create a second charge.
 */
public final class ExampleChargeBook {
    private final ConcurrentHashMap<UUID, ExampleGateway.Frozen> open = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> charged = new ConcurrentHashMap<>();

    public void freeze(UUID intentId, ExampleGateway.Frozen frozen) {
        if (intentId == null || frozen == null) {
            throw new IllegalArgumentException("A charge needs an intent");
        }
        open.putIfAbsent(intentId, frozen);
    }

    public Optional<ExampleGateway.Frozen> open(UUID intentId) {
        if (charged.containsKey(intentId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(open.get(intentId));
    }

    public boolean alreadyCharged(UUID intentId) {
        return charged.containsKey(intentId);
    }

    public long chargedAmount(UUID intentId) {
        return charged.getOrDefault(intentId, 0L);
    }

    public void markCharged(UUID intentId, long amountRials) {
        charged.putIfAbsent(intentId, amountRials);
        open.remove(intentId);
    }
}
