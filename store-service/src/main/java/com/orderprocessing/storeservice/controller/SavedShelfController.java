package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.SavedProductResponse;
import com.orderprocessing.storeservice.dto.SavedShelfRequest;
import com.orderprocessing.storeservice.service.SavedShelfService;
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
@RequestMapping("/api/store/me/saved")
@PreAuthorize("hasRole('USER')")
public class SavedShelfController {
    private final SavedShelfService shelf;

    public SavedShelfController(SavedShelfService shelf) {
        this.shelf = shelf;
    }

    @PostMapping
    public SavedProductResponse save(@AuthenticationPrincipal Jwt jwt, @RequestBody SavedShelfRequest request) {
        return shelf.save(userId(jwt), request.productId());
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID productId) {
        shelf.remove(userId(jwt), productId);
    }

    @GetMapping
    public List<SavedProductResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return shelf.list(userId(jwt));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
