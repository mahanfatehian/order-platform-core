package com.orderprocessing.storeservice.shop;

import java.util.ArrayList;
import java.util.List;

/**
 * A restock watch asks to be told when a pictured product can be bought again.
 * Watching does not receive stock and does not move the wallet.
 */
public final class RestockWatch {
    private RestockWatch() {
    }

    public static List<String> canWatch(boolean found, boolean active, boolean pictured, int available) {
        if (!found) {
            return List.of("That product was not found.");
        }
        List<String> problems = new ArrayList<>();
        if (!active) {
            problems.add("A product that is not for sale cannot be watched.");
        }
        if (!pictured) {
            problems.add("A product with no picture cannot be watched.");
        }
        if (available >= 1) {
            problems.add("A product that can be bought is not a restock watch.");
        }
        return List.copyOf(problems);
    }

    public static boolean affectsWallet() {
        return false;
    }

    public static boolean receivesStock() {
        return false;
    }
}
