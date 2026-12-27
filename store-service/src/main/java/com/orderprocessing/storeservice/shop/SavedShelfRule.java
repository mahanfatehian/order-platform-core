package com.orderprocessing.storeservice.shop;

import java.util.ArrayList;
import java.util.List;

/**
 * A saved product is kept for later. Saving does not add it to the cart, change stock, or move money.
 */
public final class SavedShelfRule {
    private SavedShelfRule() {
    }

    public static List<String> canSave(boolean found, boolean active, boolean pictured) {
        if (!found) {
            return List.of("That product was not found.");
        }
        List<String> problems = new ArrayList<>();
        if (!active) {
            problems.add("A product that is not for sale cannot be saved.");
        }
        if (!pictured) {
            problems.add("A product with no picture cannot be saved.");
        }
        return List.copyOf(problems);
    }

    public static boolean canCart(boolean active, boolean pictured, int availableQuantity) {
        return active && pictured && availableQuantity >= 1;
    }

    public static boolean affectsWallet() {
        return false;
    }

    public static boolean changesStock() {
        return false;
    }
}
