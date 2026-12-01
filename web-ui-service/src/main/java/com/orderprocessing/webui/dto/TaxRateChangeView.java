package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record TaxRateChangeView(UUID id, String country, int previousBps, int nextBps, UUID actorUserId, Instant changedAt) {
}
