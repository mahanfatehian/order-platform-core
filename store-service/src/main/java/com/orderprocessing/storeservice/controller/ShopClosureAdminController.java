package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.ShopClosureRequest;
import com.orderprocessing.storeservice.dto.ShopClosureResponse;
import com.orderprocessing.storeservice.service.ShopClosureService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/store/admin/closures")
@PreAuthorize("hasRole('ADMIN')")
public class ShopClosureAdminController {
    private final ShopClosureService closures;

    public ShopClosureAdminController(ShopClosureService closures) {
        this.closures = closures;
    }

    @GetMapping
    public List<ShopClosureResponse> list() {
        return closures.list().stream().map(ShopClosureResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShopClosureResponse add(@RequestBody ShopClosureRequest request) {
        return ShopClosureResponse.from(closures.add(request.date(), request.reason()));
    }

    @DeleteMapping("/{date}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable LocalDate date) {
        closures.remove(date);
    }
}
