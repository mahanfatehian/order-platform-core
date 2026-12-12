package com.orderprocessing.gateway;

import java.util.UUID;

/**
 * The amount is frozen in rials before the buyer leaves for the gateway. Minor unit is 1. Do not multiply by 100.
 *
 * @param amountRials positive rials, never tomans
 * @param currency    must be IRR
 * @param returnUrl   where the shop brings the buyer back; not a card form
 */
public record GatewayStart(UUID intentId, long amountRials, String currency, String returnUrl) {
}
