package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.CreateOrderRequest;
import com.orderprocessing.orderservice.dto.OrderResponse;
import com.orderprocessing.orderservice.dto.OrderStatusHistoryResponse;
import com.orderprocessing.orderservice.dto.PageResponse;
import com.orderprocessing.orderservice.dto.ShipOrderRequest;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.dto.ReturnQueueRow;
import com.orderprocessing.orderservice.dto.ReturnResponse;
import com.orderprocessing.orderservice.service.OrderService;
import com.orderprocessing.orderservice.service.ReturnService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {
    private static final Set<String> SORT_FIELDS = Set.of("createdAt", "updatedAt", "status", "totalAmount");
    private final OrderService orderService;
    private final ReturnService returns;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<OrderResponse> getAllOrders(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Order.Status status,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return orderService.getAdminOrders(status, userId, orderId, search, pageRequest(page, size, sort));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<OrderResponse> getAdminOrders(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Order.Status status,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return orderService.getAdminOrders(status, userId, orderId, search, pageRequest(page, size, sort));
    }

    @GetMapping("/fulfillment")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'DELIVERY')")
    public PageResponse<OrderResponse> getFulfillmentOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Order.Status status,
            @RequestParam(defaultValue = "createdAt,asc") String sort) {
        return orderService.getFulfillmentOrders(status, authorities(authentication),
                pageRequest(page, size, sort));
    }

    @GetMapping("/fulfillment/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'DELIVERY')")
    public OrderResponse getFulfillmentOrder(@PathVariable UUID id, Authentication authentication) {
        return orderService.getFulfillmentOrder(id, authorities(authentication));
    }

    @GetMapping("/my-orders")
    public PageResponse<OrderResponse> getMyOrders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Order.Status status,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return orderService.getMyOrders(userId(jwt), status, pageRequest(page, size, sort));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        OrderResponse created = orderService.createOrder(userId(jwt), request, idempotencyKey,
                correlationId(correlationId));
        return ResponseEntity.created(URI.create("/api/orders/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                  Authentication authentication) {
        return orderService.getOrder(id, userId(jwt), isAdmin(authentication));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                     Authentication authentication,
                                     @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        return orderService.cancelOrder(id, userId(jwt), isAdmin(authentication), correlationId(correlationId));
    }

    @PostMapping("/{id}/pack")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public OrderResponse packOrder(@PathVariable UUID id,
                                   @AuthenticationPrincipal Jwt jwt,
                                   @RequestHeader(value = "X-Correlation-Id", required = false)
                                   String correlationId) {
        return orderService.packOrder(id, userId(jwt), correlationId(correlationId));
    }

    @PostMapping("/{id}/ship")
    @PreAuthorize("hasRole('DELIVERY')")
    public OrderResponse shipOrder(@PathVariable UUID id,
                                   @AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody(required = false) ShipOrderRequest request,
                                   @RequestHeader(value = "X-Correlation-Id", required = false)
                                   String correlationId) {
        return orderService.shipOrder(id, userId(jwt), correlationId(correlationId),
                request == null ? null : request.trackingReference());
    }

    @PostMapping("/{id}/deliver")
    @PreAuthorize("hasRole('DELIVERY')")
    public OrderResponse deliverOrder(@PathVariable UUID id,
                                      @AuthenticationPrincipal Jwt jwt,
                                      @RequestHeader(value = "X-Correlation-Id", required = false)
                                      String correlationId) {
        return orderService.deliverOrder(id, userId(jwt), correlationId(correlationId));
    }

    @GetMapping("/returns/requested")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public List<ReturnQueueRow> requestedReturns() {
        return returns.requested();
    }

    @GetMapping("/{id}/return")
    public ReturnResponse ownedReturn(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return returns.owned(id, userId(jwt));
    }

    @PostMapping("/{id}/return")
    public ReturnResponse requestReturn(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return returns.request(id, userId(jwt));
    }

    @PostMapping("/{id}/return/accept")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public ReturnResponse acceptReturn(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                       @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        return returns.accept(id, userId(jwt), correlationId(correlationId));
    }

    @PostMapping("/{id}/return/reject")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public ReturnResponse rejectReturn(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return returns.reject(id, userId(jwt));
    }

    @GetMapping("/{id}/history")
    public List<OrderStatusHistoryResponse> getOrderHistory(@PathVariable UUID id,
                                                            @AuthenticationPrincipal Jwt jwt,
                                                            Authentication authentication) {
        return orderService.getOrderHistory(id, userId(jwt), canViewAnyOrder(authentication));
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse getAdminOrder(@PathVariable UUID id) {
        return orderService.getAdminOrder(id);
    }

    @PostMapping("/admin/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse cancelAdminOrder(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                          @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        return orderService.cancelOrder(id, userId(jwt), true, correlationId(correlationId));
    }

    static PageRequest pageRequest(int page, int size, String sortValue) {
        String[] parts = sortValue == null ? new String[0] : sortValue.split(",", 2);
        String property = parts.length == 0 || !SORT_FIELDS.contains(parts[0]) ? "createdAt" : parts[0];
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        // created_at is not unique, and LIMIT/OFFSET over a non-unique sort has no defined order inside a tie.
        // Two pages served by different plans can then repeat a row and skip another. id breaks every tie.
        return PageRequest.of(page, size, Sort.by(direction, property).and(Sort.by(direction, "id")));
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private boolean canViewAnyOrder(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(a -> Set.of(
                "ROLE_ADMIN", "ROLE_WAREHOUSE", "ROLE_DELIVERY").contains(a.getAuthority()));
    }

    private Set<String> authorities(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toUnmodifiableSet());
    }

    private String correlationId(String value) {
        return value == null || value.isBlank() ? UUID.randomUUID().toString() : value;
    }
}
