package com.orderprocessing.webui.shop;

import java.util.List;

public final class OperatorNav {
    private OperatorNav() {
    }

    public static List<OperatorLink> admin() {
        return List.of(
                link("/admin/invoices", "Invoice copies", "A copy does not issue and does not name a tax authority."),
                link("/admin/carrier-rejections", "Carrier rejections", "A rejection has no price and does not ship."),
                link("/admin/mail/kinds", "Mail kinds", "A count has no body and reading does not retry."),
                link("/admin/low-stock", "Low stock", "The list does not receive stock."),
                link("/admin/picture-gaps", "Missing pictures", "The list does not upload a picture."),
                link("/admin/status-history", "Status history", "The read does not change an order."),
                link("/admin/fulfillment-gaps", "Fulfillment gaps", "The read does not write an address or ship."),
                link("/admin/closures", "Closures", "Reading the list does not charge. A closure is not a launch."),
                link("/admin/price-journal", "Price journal", "Reading does not change the price."),
                link("/admin/questions", "Questions", "A reply does not change the order or the wallet."),
                link("/admin/checkout-sheets", "Checkout sheets", "Reading does not place an order and does not charge."),
                link("/admin/restock-watches", "Restock watches", "Reading does not receive stock."),
                link("/admin/shelf-places", "Shelf places", "Reading does not change quantity."),
                link("/admin/care-lines", "Care lines", "Saving does not change the price."),
                link("/admin/weights", "Weights", "Saving does not change the price or the stock."),
                link("/admin/damage-reports", "Damage reports", "Reading does not refund and does not change an order."),
                link("/admin/reorder-points", "Reorder points", "Reading does not change quantity."),
                link("/admin/warranties", "Warranties", "Saving does not change the price or the stock."),
                link("/admin/gift-notes", "Gift notes", "Reading does not charge and does not change an order."),
                link("/admin/shelf-labels", "Shelf labels", "Saving does not change the price."),
                link("/admin/quiet-hour", "Quiet hour", "Reading does not ship and does not charge."),
                link("/admin/preparation-days", "Preparation days", "Saving does not change the price or the stock."),
                link("/admin/open-hour", "Open hour", "Reading does not pack and does not charge."),
                link("/admin/readiness", "Readiness", "A clear count is not a launch."));
    }

    public static List<OperatorLink> customer() {
        return List.of(
                link("/account/invoices", "Invoices", "These copies do not issue and do not move money."),
                link("/account/questions", "Questions", "Asking does not charge the wallet."),
                link("/account/saved", "Saved", "Saving does not charge and does not add the product to the cart."),
                link("/account/restock", "Restock", "Watching does not receive stock and does not charge."),
                link("/account/damage", "Damage", "Filing a report does not refund the wallet."),
                link("/account/gifts", "Gifts", "Leaving a note does not charge the wallet."),
                link("/account/pickup", "Pickup", "Reading a code does not ship."),
                link("/account/door", "Door code", "Leaving a code does not ship and does not charge."));
    }

    private static OperatorLink link(String path, String label, String rule) {
        return new OperatorLink(path, label, rule);
    }
}
