package com.orderprocessing.webui.dto;

import java.util.UUID;

public record TopupChargeView(boolean charged, String reason, String outcome, UUID ledgerEntryId) {
}
