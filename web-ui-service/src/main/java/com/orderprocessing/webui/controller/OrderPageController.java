package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.PaginationLinks;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.shop.BuyAgain;
import com.orderprocessing.webui.shop.BuyAgainNotice;
import com.orderprocessing.webui.shop.CustomerInvoice;
import com.orderprocessing.webui.shop.CustomerReturn;
import com.orderprocessing.webui.shop.FulfillmentChecklist;
import com.orderprocessing.webui.shop.RepeatCart;
import com.orderprocessing.webui.shop.ReturnOffer;
import com.orderprocessing.webui.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/app/orders")
public class OrderPageController {
    private final AuthenticatedPlatformClient client;
    private final CartService cart;
    public OrderPageController(AuthenticatedPlatformClient client, CartService cart) {
        this.client = client;
        this.cart = cart;
    }

    @GetMapping
    public String orders(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size, Model model) {
        int safeSize = Math.max(1, Math.min(size, 50));
        PageResponse<OrderView> orders = client.myOrders(Math.max(page, 0), safeSize);
        model.addAttribute("orders", orders);
        model.addAttribute("orderPagination", PaginationLinks.forPage(orders, "/app/orders", "page",
                safeSize == 10 ? java.util.Map.of() : java.util.Map.of("size", safeSize)));
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable UUID id, Model model) {
        populateStatusModel(id, model);
        return "orders/detail";
    }

    @GetMapping("/{id}/status")
    public String status(@PathVariable UUID id, Model model) {
        populateStatusModel(id, model);
        return "orders/_status";
    }

    @GetMapping("/{id}/invoice")
    public String invoice(@PathVariable UUID id, Model model) {
        model.addAttribute("invoice", CustomerInvoice.from(client.order(id)));
        return "orders/invoice";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable UUID id, RedirectAttributes redirect) {
        try {
            client.cancelOrder(id);
            redirect.addFlashAttribute("success", "Order cancelled. Reserved inventory will be released once.");
        } catch (BackendClientException exception) {
            if (exception.getStatus().value() != 409) throw exception;
            redirect.addFlashAttribute("warning",
                    "This order has already entered fulfillment and can no longer be cancelled.");
        }
        return "redirect:/app/orders/" + id;
    }

    @PostMapping("/{id}/return")
    public String requestReturn(@PathVariable UUID id, RedirectAttributes redirect) {
        try {
            client.requestReturn(id);
            redirect.addFlashAttribute("success", "Return requested. The order stays delivered until the warehouse decides.");
        } catch (BackendClientException exception) {
            if (exception.getStatus().value() != 409) throw exception;
            redirect.addFlashAttribute("warning", "This order cannot be returned.");
        }
        return "redirect:/app/orders/" + id;
    }

    @PostMapping("/{id}/again")
    public String buyAgain(@PathVariable UUID id, jakarta.servlet.http.HttpSession session, RedirectAttributes redirect) {
        OrderView order = client.order(id);
        java.util.List<com.orderprocessing.webui.dto.ProductView> products = new java.util.ArrayList<>();
        for (com.orderprocessing.webui.dto.OrderItemView item : order.items()) {
            try {
                products.add(client.product(item.productId()));
            } catch (BackendClientException exception) {
                if (exception.getStatus().value() != 404) {
                    throw exception;
                }
            }
        }
        var picks = BuyAgain.picks(order.items(), products, 0);
        RepeatCart.quantities(picks).forEach((productId, quantity) -> cart.put(session, productId, quantity));
        if (BuyAgainNotice.added(picks)) {
            redirect.addFlashAttribute("success", BuyAgainNotice.of(picks));
        } else {
            redirect.addFlashAttribute("warning", BuyAgainNotice.of(picks));
        }
        return "redirect:/app/cart";
    }

    private void populateStatusModel(UUID id, Model model) {
        OrderView order = client.order(id);
        model.addAttribute("order", order);
        model.addAttribute("receipt", com.orderprocessing.webui.shop.CustomerReceipt.of(order));
        model.addAttribute("openSteps", FulfillmentChecklist.openSteps(order));
        model.addAttribute("history", client.orderHistory(id));
        model.addAttribute("returnStatus", recordedReturn(id));
        model.addAttribute("returnOffer", ReturnOffer.sentence(
                order.returnDaysSnapshot(), order.deliveredAt(), java.time.Instant.now()));
        model.addAttribute("statusEndpoint", "/app/orders/" + id + "/status");
        model.addAttribute("cancelEndpoint", "/app/orders/" + id + "/cancel");
    }

    private CustomerReturn recordedReturn(UUID id) {
        try {
            return CustomerReturn.from(client.orderReturn(id));
        } catch (BackendClientException exception) {
            if (exception.getStatus().value() == 404) {
                return null;
            }
            throw exception;
        }
    }
}
