package com.orderprocessing.gateway;

/**
 * Where to send the buyer. {@code authority} is an opaque token from the gateway, not a card number.
 */
public record GatewayRedirect(String gatewayId, String location, String authority) {
}
