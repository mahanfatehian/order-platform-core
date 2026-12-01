package com.orderprocessing.orderservice.tax;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/tax-rates")
public class TaxRateController {
    private final TaxRateService taxRates;

    public TaxRateController(TaxRateService taxRates) {
        this.taxRates = taxRates;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> current() {
        TaxTable table = taxRates.current();
        return Map.of("country", TaxTable.COUNTRY, "rateBps", table.rateBps());
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TaxRateChangeView> history() {
        return taxRates.history();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> setIran(@RequestBody SetTaxRateRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        TaxTable table = taxRates.setIranRate(request.rateBps(), actor(jwt));
        return Map.of("country", TaxTable.COUNTRY, "rateBps", table.rateBps());
    }

    private UUID actor(Jwt jwt) {
        if (jwt == null) {
            return null;
        }
        String claim = jwt.getClaimAsString("userId");
        if (claim == null || claim.isBlank()) {
            return null;
        }
        return UUID.fromString(claim);
    }

    public record SetTaxRateRequest(int rateBps) {
    }
}
