package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.model.Order;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class FulfillmentAccess {
    private FulfillmentAccess() {
    }

    public static Set<Order.Status> queue(Set<String> actorRoles) {
        Set<Order.Status> allowed = new LinkedHashSet<>();
        if (actorRoles != null && actorRoles.contains("ROLE_WAREHOUSE")) {
            allowed.add(Order.Status.CONFIRMED);
        }
        if (actorRoles != null && actorRoles.contains("ROLE_DELIVERY")) {
            allowed.add(Order.Status.PACKAGED);
            allowed.add(Order.Status.SHIPPED);
        }
        return Collections.unmodifiableSet(allowed);
    }

    public static Set<Order.Status> slip(Set<String> actorRoles) {
        Set<Order.Status> allowed = new LinkedHashSet<>(queue(actorRoles));
        if (actorRoles != null && actorRoles.contains("ROLE_WAREHOUSE")) {
            allowed.add(Order.Status.PACKAGED);
        }
        return Collections.unmodifiableSet(allowed);
    }
}
