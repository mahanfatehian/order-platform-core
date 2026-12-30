package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.PublicStoreClient;
import com.orderprocessing.webui.dto.PublicProductView;
import com.orderprocessing.webui.dto.PublicShelfView;
import com.orderprocessing.webui.dto.ShopWindowView;
import com.orderprocessing.webui.service.SessionTokenService;
import com.orderprocessing.webui.shop.PublicCatalog;
import com.orderprocessing.webui.shop.ShopFront;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
public class PublicShopController {
    private final PublicCatalog catalog = new PublicCatalog();
    private final PublicStoreClient store;
    private final SessionTokenService tokens;

    public PublicShopController(PublicStoreClient store, SessionTokenService tokens) {
        this.store = store;
        this.tokens = tokens;
    }

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "false") boolean inStock,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        try {
            PublicShelfView shelf = store.shelf(q, category, inStock, page);
            model.addAttribute("window", ShopFront.windowOrDefault(shelf.window()));
            model.addAttribute("categories", shelf.categories() == null ? List.of() : shelf.categories());
            model.addAttribute("shelves", ShopFront.shelves(shelf));
            model.addAttribute("truncated", shelf.truncated());
            model.addAttribute("unavailable", false);
        } catch (RestClientException exception) {
            model.addAttribute("window", new ShopWindowView("Shop", "", ""));
            model.addAttribute("categories", List.of());
            model.addAttribute("shelves", List.of());
            model.addAttribute("truncated", false);
            model.addAttribute("unavailable", true);
        }
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("inStock", inStock);
        model.addAttribute("page", Math.max(0, page));
        model.addAttribute("buyHref", ShopFront.buyHref());
        ShopWindowView shown = (ShopWindowView) model.getAttribute("window");
        java.time.LocalDate today = java.time.LocalDate.now(com.orderprocessing.webui.shop.ShopDay.TEHRAN);
        java.util.List<java.time.LocalDate> closures = shown == null ? java.util.List.of() : shown.closures();
        boolean closedToday = com.orderprocessing.webui.shop.ShopDay.closedOn(today, closures);
        model.addAttribute("shopOpen", com.orderprocessing.webui.shop.ShopDay.openToday(
                shown == null ? null : shown.openDays(), today, closures));
        model.addAttribute("closedToday", closedToday);
        model.addAttribute("returnDays", shown == null ? 30 : shown.returnDays());
        model.addAttribute("promiseLines", com.orderprocessing.webui.shop.PromiseCopy.lines(
                shown == null ? null : shown.openDays(),
                shown == null ? 30 : shown.returnDays(),
                true, today, closures));
        return "shop/index";
    }

    @GetMapping("/shop/products/{id}")
    public String product(@PathVariable UUID id, Model model) {
        PublicProductView product = store.product(id);
        model.addAttribute("product", product);
        model.addAttribute("care", store.care(id));
        model.addAttribute("weight", store.weight(id));
        model.addAttribute("buyHref", ShopFront.buyHref());
        return "shop/product";
    }

    @GetMapping("/shop/products/{id}/pictures/{pictureId}")
    public ResponseEntity<byte[]> picture(@PathVariable UUID id, @PathVariable UUID pictureId) {
        byte[] bytes = store.picture(id, pictureId);
        return ResponseEntity.ok().body(bytes == null ? new byte[0] : bytes);
    }

    @GetMapping("/admin/shop-window")
    public String editWindow(Model model) {
        model.addAttribute("window", store.window());
        return "admin/shop-window";
    }

    @PostMapping("/admin/shop-window")
    public String saveWindow(@RequestParam String displayName, @RequestParam(defaultValue = "") String notice,
                             @RequestParam(defaultValue = "") String supportEmail,
                             @RequestParam(defaultValue = "MON,TUE,WED,THU,FRI,SAT,SUN") String openDays,
                             @RequestParam(defaultValue = "30") int returnDays,
                             @RequestParam(defaultValue = "0") long minOrderRials,
                             @RequestParam(defaultValue = "0") int maxUnits,
                             RedirectAttributes redirect) {
        String token = tokens.current().orElseThrow().accessToken();
        store.replaceWindow(token, displayName, notice, supportEmail, openDays, returnDays, minOrderRials, maxUnits);
        redirect.addFlashAttribute("success", "Shop window saved");
        return "redirect:/shop";
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String robots() {
        return catalog.robots();
    }

    @GetMapping("/terms")
    public String terms() {
        return "legal/terms";
    }

    @GetMapping("/privacy")
    public String privacy() {
        return "legal/privacy";
    }

    @GetMapping("/contact")
    public String contact() {
        return "legal/contact";
    }
}

