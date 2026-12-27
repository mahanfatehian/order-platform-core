package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.AddressView;
import com.orderprocessing.webui.dto.CartView;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.ShopWindowView;
import com.orderprocessing.webui.dto.WalletBalanceView;
import com.orderprocessing.webui.money.CheckoutCharge;
import com.orderprocessing.webui.money.CheckoutReview;
import com.orderprocessing.webui.money.CheckoutShortfall;
import org.springframework.beans.factory.annotation.Value;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

@Controller
@RequestMapping("/app/checkout")
public class CheckoutController {
    private static final String KEY = CheckoutController.class.getName() + ".IDEMPOTENCY_KEY";
    private static final String REVIEWED_CART = CheckoutController.class.getName() + ".REVIEWED_CART";
    private static final String REVIEWED_ADDRESS = CheckoutController.class.getName() + ".REVIEWED_ADDRESS";
    private final CartService cartService;
    private final AuthenticatedPlatformClient client;
    private final com.orderprocessing.webui.client.PublicStoreClient shop;
    private final int taxRateBps;

    public CheckoutController(CartService cartService, AuthenticatedPlatformClient client,
                              com.orderprocessing.webui.client.PublicStoreClient shop,
                              @Value("${shop.tax-rate-bps:0}") int taxRateBps) {
        if (taxRateBps < 0 || taxRateBps > CheckoutCharge.MAX_BPS) {
            throw new IllegalArgumentException("shop.tax-rate-bps must be between 0 and 10000");
        }
        this.cartService = cartService;
        this.client = client;
        this.shop = shop;
        this.taxRateBps = taxRateBps;
    }

    @GetMapping
    public String review(HttpSession session, Model model, RedirectAttributes redirect) {
        Map<UUID, Integer> quantities = cartService.checkoutSnapshot(session);
        if (quantities.isEmpty()) { redirect.addFlashAttribute("warning", "Your cart is empty"); return "redirect:/app/cart"; }
        if (!shopOpen()) {
            redirect.addFlashAttribute("warning", "The shop is closed today. Nothing was charged.");
            return "redirect:/shop";
        }
        CartView quote = client.quote(quantities);
        List<AddressView> addresses = addresses();
        UUID selectedAddressId = selected(addresses);
        String key = checkoutKeyFor(session, quantities);
        WalletBalanceView balance = client.myWalletBalance();
        CheckoutReview review = new CheckoutReview(CheckoutCharge.quote(quote.total(), taxRateBps), balance, quote.checkoutReady());
        session.setAttribute(KEY, key);
        session.setAttribute(REVIEWED_CART, new LinkedHashMap<>(quantities));
        if (selectedAddressId == null) {
            session.removeAttribute(REVIEWED_ADDRESS);
        } else {
            session.setAttribute(REVIEWED_ADDRESS, selectedAddressId);
        }
        model.addAttribute("cart", quote);
        model.addAttribute("addresses", addresses);
        model.addAttribute("selectedAddressId", selectedAddressId);
        model.addAttribute("idempotencyKey", key);
        model.addAttribute("wallet", balance);
        model.addAttribute("charge", review.charge());
        model.addAttribute("walletShort", review.shortBalance());
        model.addAttribute("shortfall", CheckoutShortfall.rials(
                review.charge().chargedMinor(), balance == null ? null : balance.available()));
        model.addAttribute("sheet", checkoutSheet(quote, balance, ""));
        return "checkout/review";
    }

    @PostMapping
    public String create(@RequestParam String idempotencyKey,
                         @RequestParam(required = false) UUID addressId,
                         @RequestParam(required = false) String courierNote,
                         HttpSession session, RedirectAttributes redirect) {
        Object expected = session.getAttribute(KEY);
        if (expected == null || !expected.equals(idempotencyKey)) {
            clearCheckoutAttempt(session);
            redirect.addFlashAttribute("error", "Checkout confirmation expired. Review your cart again.");
            return "redirect:/app/checkout";
        }
        Map<UUID, Integer> quantities = cartService.checkoutSnapshot(session);
        if (quantities.isEmpty()) {
            clearCheckoutAttempt(session);
            return "redirect:/app/cart";
        }
        if (!shopOpen()) {
            clearCheckoutAttempt(session);
            redirect.addFlashAttribute("warning", "The shop is closed today. Nothing was charged.");
            return "redirect:/shop";
        }
        if (!(session.getAttribute(REVIEWED_CART) instanceof Map<?, ?> reviewed)
                || !reviewed.equals(quantities)) {
            clearCheckoutAttempt(session);
            redirect.addFlashAttribute("warning", "Your cart changed after review. Confirm the refreshed total before ordering.");
            return "redirect:/app/checkout";
        }
        if (addressId == null) {
            redirect.addFlashAttribute("warning", "Choose a ship-to address before placing the order.");
            return "redirect:/app/checkout";
        }
        CartView quote = client.quote(quantities);
        if (!quote.checkoutReady()) {
            clearCheckoutAttempt(session);
            redirect.addFlashAttribute("warning", "Availability changed. Review the updated cart before ordering.");
            return "redirect:/app/cart";
        }
        WalletBalanceView balance = client.myWalletBalance();
        CheckoutCharge charge = CheckoutCharge.quote(quote.total(), taxRateBps);
        if (!charge.canSpend(balance == null ? null : balance.available())) {
            redirect.addFlashAttribute("warning", "Wallet balance is not enough for this order. Your cart was kept.");
            return "redirect:/app/cart";
        }
        ShopWindowView rules = shopRules();
        if (rules != null && com.orderprocessing.webui.shop.OrderFloor.below(charge.goodsMinor(), rules.minOrderRials())) {
            redirect.addFlashAttribute("warning", "This order is below the shop minimum. Nothing was charged.");
            return "redirect:/app/cart";
        }
        if (rules != null && quantities.values().stream().anyMatch(qty -> com.orderprocessing.webui.shop.UnitCap.over(qty, rules.maxUnits()))) {
            redirect.addFlashAttribute("warning", "A line is over the shop quantity cap. Nothing was charged.");
            return "redirect:/app/cart";
        }
        String note = courierNote == null ? "" : courierNote;
        if (!note.isBlank()) {
            try {
                saveCheckoutSheet(quote, balance, note);
            } catch (BackendClientException exception) {
                if (exception.getStatus().value() == 400) {
                    redirect.addFlashAttribute("warning", "The courier note was refused. Nothing was charged.");
                    return "redirect:/app/checkout";
                }
            } catch (RuntimeException ignored) {
            }
        }
        OrderView order;
        try {
            if (note.isBlank()) {
                order = client.createOrder(quantities, addressId, idempotencyKey, copiedReturnDays());
            } else {
                order = client.createOrder(quantities, addressId, idempotencyKey, copiedReturnDays(), note);
            }
        } catch (BackendClientException exception) {
            if ("INSUFFICIENT_FUNDS".equals(exception.getCode()) || "WALLET_NOT_FOUND".equals(exception.getCode())) {
                redirect.addFlashAttribute("warning",
                        "Wallet balance is not enough for this order. Your cart was kept.");
                return "redirect:/app/cart";
            }
            if (exception.getStatus().value() != 409) throw exception;
            clearCheckoutAttempt(session);
            redirect.addFlashAttribute("warning",
                    "Inventory changed while the order was being placed. Your cart was kept so you can review it and try again.");
            return "redirect:/app/cart";
        }
        cartService.removeOrdered(session, quantities);
        clearCheckoutAttempt(session);
        redirect.addFlashAttribute("success", "Order received. Inventory confirmation is in progress.");
        return "redirect:/app/orders/" + order.id();
    }

    public String placeFromSession(HttpSession session, RedirectAttributes redirect) {
        if (!(session.getAttribute(KEY) instanceof String idempotencyKey)
                || !(session.getAttribute(REVIEWED_ADDRESS) instanceof UUID addressId)) {
            redirect.addFlashAttribute("warning", "Wallet charged. Choose a ship-to address, then place the order.");
            return "redirect:/app/checkout";
        }
        return create(idempotencyKey, addressId, "", session, redirect);
    }

    /**
     * Keeps the outstanding key while the cart is unchanged.
     *
     * <p>Minting a fresh one on every render defeats the key's purpose. Only a 409 is handled around
     * createOrder, so a lost response, a read timeout against an order-service that already committed, leaves
     * the cart and the key in place and the shopper on an error page. Re-rendering the review page with a new
     * key makes the retry look like fresh intent, and order-service writes a second order for a cart that was
     * already placed. Reusing the key means the retry replays the original order instead.
     *
     * <p>A changed cart is genuinely different intent and earns a new key, which is also what order-service
     * requires: replaying a key with different quantities is an idempotency conflict, not a replay.
     */
    private String checkoutKeyFor(HttpSession session, Map<UUID, Integer> quantities) {
        if (session.getAttribute(KEY) instanceof String outstanding
                && session.getAttribute(REVIEWED_CART) instanceof Map<?, ?> reviewed
                && reviewed.equals(quantities)) {
            return outstanding;
        }
        return UUID.randomUUID().toString();
    }

    private List<AddressView> addresses() {
        List<AddressView> addresses = client.addresses();
        return addresses == null ? List.of() : addresses;
    }

    private UUID selected(List<AddressView> addresses) {
        return addresses.stream().filter(AddressView::defaultAddress).map(AddressView::id).findFirst()
                .orElseGet(() -> addresses.isEmpty() ? null : addresses.getFirst().id());
    }

    private void clearCheckoutAttempt(HttpSession session) {
        session.removeAttribute(KEY);
        session.removeAttribute(REVIEWED_CART);
        session.removeAttribute(REVIEWED_ADDRESS);
    }

    private com.orderprocessing.webui.dto.CheckoutSheetView checkoutSheet(CartView quote, WalletBalanceView balance,
                                                                               String courierNote) {
        try {
            return saveCheckoutSheet(quote, balance, courierNote);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private com.orderprocessing.webui.dto.CheckoutSheetView saveCheckoutSheet(CartView quote, WalletBalanceView balance,
                                                                             String courierNote) {
            ShopWindowView rules = shopRules();
            java.util.ArrayList<java.util.Map<String, Object>> lines = new java.util.ArrayList<>();
            for (com.orderprocessing.webui.dto.QuoteItemView item : quote.items()) {
                com.orderprocessing.webui.dto.ProductView product = client.product(item.productId());
                java.util.Map<String, Object> line = new LinkedHashMap<>();
                line.put("productId", item.productId());
                line.put("name", item.name());
                line.put("unitRials", item.unitPrice().longValue());
                line.put("quantity", item.requestedQuantity());
                line.put("available", item.availableQuantity());
                line.put("active", item.active());
                line.put("pictured", product.pictureId() != null);
                lines.add(line);
            }
            java.util.Map<String, Object> body = new LinkedHashMap<>();
            body.put("lines", lines);
            body.put("rateBps", taxRateBps);
            body.put("availableRials", balance == null ? null : balance.available());
            body.put("shopOpen", shopOpen());
            body.put("minimumRials", rules == null ? 0L : rules.minOrderRials());
            body.put("maxUnits", rules == null ? 0 : rules.maxUnits());
            body.put("browserRials", 0L);
            body.put("courierNote", courierNote == null ? "" : courierNote);
            return client.saveCheckoutSheet(body);
    }

    private boolean shopOpen() {
        try {
            com.orderprocessing.webui.dto.ShopWindowView window = shop.window();
            return com.orderprocessing.webui.shop.ShopDay.openToday(
                    window == null ? null : window.openDays(),
                    window == null ? java.util.List.of() : window.closures());
        } catch (org.springframework.web.client.RestClientException exception) {
            return false;
        }
    }

    private Integer copiedReturnDays() {
        ShopWindowView window = shopRules();
        return window == null ? 30 : window.returnDays();
    }

    private ShopWindowView shopRules() {
        try {
            return shop.window();
        } catch (org.springframework.web.client.RestClientException exception) {
            return null;
        }
    }
}
