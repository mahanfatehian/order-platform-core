package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.QuietHourRequest;
import com.orderprocessing.storeservice.dto.QuietHourResponse;
import com.orderprocessing.storeservice.service.QuietHourService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store/admin/quiet-hour")
@PreAuthorize("hasRole('ADMIN')")
public class QuietHourAdminController {
    private final QuietHourService hours;

    public QuietHourAdminController(QuietHourService hours) {
        this.hours = hours;
    }

    @GetMapping
    public QuietHourResponse current() {
        return hours.current();
    }

    @PutMapping
    public QuietHourResponse set(@RequestBody QuietHourRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("A quiet hour needs an hour");
        }
        return hours.set(request.hour());
    }
}
