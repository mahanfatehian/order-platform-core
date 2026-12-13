package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.TopupChargeView;
import com.orderprocessing.webui.dto.TopupStartView;
import com.orderprocessing.webui.money.SalePlacement;
import com.orderprocessing.webui.money.TopupReturn;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
public class TopupPageController {
    static final String PENDING = TopupPageController.class.getName() + ".PENDING";
    private final AuthenticatedPlatformClient client;
    private final CheckoutController checkout;

    public TopupPageController(AuthenticatedPlatformClient client, CheckoutController checkout) {
        this.client = client;
        this.checkout = checkout;
    }

    @GetMapping("/app/topup")
    public String form(@RequestParam(required = false) UUID intent,
                       @RequestParam(required = false) String authority,
                       HttpSession session, Model model, RedirectAttributes redirect) {
        TopupReturn.Pending pending = pending(session);
        if (TopupReturn.canComplete(pending, intent, authority)) {
            TopupChargeView result = client.completeTopup(intent, authority, "OK", pending.amountRials());
            session.removeAttribute(PENDING);
            if (result.charged() && SalePlacement.placeAfterCharge(true, pending.placeOrder(), pending.next())) {
                return checkout.placeFromSession(session, redirect);
            }
            if (result.charged()) {
                redirect.addFlashAttribute("success", "Wallet charged. You can place the order. This is not a launch.");
                return "redirect:" + TopupReturn.safeNext(pending.next());
            }
            model.addAttribute("charged", false);
            model.addAttribute("outcome", result.outcome());
            model.addAttribute("reason", result.reason());
            return "wallet/topup";
        }
        model.addAttribute("charged", null);
        return "wallet/topup";
    }

    @PostMapping("/app/topup")
    public String start(@RequestParam long amountRials,
                        @RequestParam(defaultValue = "/app") String next,
                        @RequestParam(defaultValue = "false") boolean placeOrder,
                        HttpSession session, Model model) {
        TopupStartView start = client.startTopup(amountRials, UUID.randomUUID().toString());
        String safeNext = TopupReturn.safeNext(next);
        session.setAttribute(PENDING, new TopupReturn.Pending(
                start.intentId(), start.amountRials(), safeNext, placeOrder && "/app/checkout".equals(safeNext)));
        model.addAttribute("start", start);
        model.addAttribute("charged", null);
        return "wallet/topup";
    }

    @PostMapping("/app/topup/callback")
    public String callback(@RequestParam UUID intentId, @RequestParam String authority, @RequestParam String rawStatus,
                           @RequestParam long reportedAmountRials, HttpSession session, Model model) {
        TopupChargeView result = client.completeTopup(intentId, authority, rawStatus, reportedAmountRials);
        session.removeAttribute(PENDING);
        model.addAttribute("charged", result.charged());
        model.addAttribute("outcome", result.outcome());
        model.addAttribute("reason", result.reason());
        return "wallet/topup";
    }

    private static TopupReturn.Pending pending(HttpSession session) {
        Object value = session.getAttribute(PENDING);
        return value instanceof TopupReturn.Pending pending ? pending : null;
    }
}
