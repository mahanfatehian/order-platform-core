package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.OpenHourRequest;
import com.orderprocessing.storeservice.dto.OpenHourResponse;
import com.orderprocessing.storeservice.service.OpenHourService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store/admin/open-hour")
@PreAuthorize("hasRole('ADMIN')")
public class OpenHourAdminController {
    private final OpenHourService hours;

    public OpenHourAdminController(OpenHourService hours) {
        this.hours = hours;
    }

    @GetMapping
    public OpenHourResponse current() {
        return hours.current();
    }

    @PutMapping
    public OpenHourResponse set(@RequestBody OpenHourRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("An open hour needs an hour");
        }
        return hours.set(request.hour());
    }
}
