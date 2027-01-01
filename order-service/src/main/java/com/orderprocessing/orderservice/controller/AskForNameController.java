package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.AskForNameRequest;
import com.orderprocessing.orderservice.dto.AskForNameResponse;
import com.orderprocessing.orderservice.service.AskForNameService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/delivery/ask-for")
@PreAuthorize("hasRole('DELIVERY')")
public class AskForNameController {
    private final AskForNameService names;

    public AskForNameController(AskForNameService names) {
        this.names = names;
    }

    @GetMapping
    public List<AskForNameResponse> list() {
        return names.list();
    }

    @PostMapping
    public AskForNameResponse store(@RequestBody AskForNameRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return names.store(request.orderId(), request.name());
    }
}
