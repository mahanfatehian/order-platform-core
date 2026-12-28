package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.RestockWatchRequest;
import com.orderprocessing.storeservice.dto.RestockWatchResponse;
import com.orderprocessing.storeservice.service.RestockWatchService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/store/me/restock-watches")
@PreAuthorize("hasRole('USER')")
public class RestockWatchController {
    private final RestockWatchService watches;

    public RestockWatchController(RestockWatchService watches) {
        this.watches = watches;
    }

    @PostMapping
    public RestockWatchResponse watch(@AuthenticationPrincipal Jwt jwt, @RequestBody RestockWatchRequest request) {
        return watches.watch(userId(jwt), request == null ? null : request.productId()).withoutUser();
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID productId) {
        watches.remove(userId(jwt), productId);
    }

    @GetMapping
    public List<RestockWatchResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return watches.mine(userId(jwt));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
