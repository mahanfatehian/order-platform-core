package com.orderprocessing.webui.dto;

import java.util.UUID;

public record TopupStartView(UUID intentId, String gatewayId, String location, String authority, long amountRials) {
}
