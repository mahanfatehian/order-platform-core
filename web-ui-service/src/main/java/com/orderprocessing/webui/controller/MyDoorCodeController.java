package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.DoorCodeView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/account/door")
@PreAuthorize("isAuthenticated()")
public class MyDoorCodeController {
    private final AuthenticatedPlatformClient client;

    public MyDoorCodeController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<DoorCodeView> codes = client.myDoorCodes();
        model.addAttribute("codes", codes == null ? List.of() : codes);
        return "orders/door";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String code, RedirectAttributes redirect) {
        try {
            client.storeDoorCode(orderId, code);
            redirect.addFlashAttribute("success", "Door code saved. The order was not shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The code was not saved. It can be stored once, while the order is confirmed, and it cannot hold a card number.");
        }
        return "redirect:/account/door";
    }
}
