package com.orderprocessing.webui.client;

import com.orderprocessing.webui.config.WebUiProperties;
import com.netflix.discovery.EurekaClient;
import com.orderprocessing.webui.dto.*;
import com.orderprocessing.webui.form.*;
import com.orderprocessing.webui.service.CartQuoteValidator;
import org.slf4j.MDC;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

@Component
public class PlatformClient {
    private final RestClient auth;
    private final RestClient users;
    private final RestClient store;
    private final RestClient orders;
    private final RestClient wallets;
    private final RestClient notifications;
    private final String storeInternalApiKey;
    private final String notificationInternalApiKey;
    private final ObjectProvider<EurekaClient> eurekaClient;
    private final CartQuoteValidator cartQuoteValidator;

    public PlatformClient(RestClient.Builder builder, WebUiProperties properties,
                          ObjectProvider<EurekaClient> eurekaClient, CartQuoteValidator cartQuoteValidator) {
        this.auth = builder.clone().baseUrl(properties.getServices().getAuthUrl()).build();
        this.users = builder.clone().baseUrl(properties.getServices().getUserUrl()).build();
        this.store = builder.clone().baseUrl(properties.getServices().getStoreUrl()).build();
        this.orders = builder.clone().baseUrl(properties.getServices().getOrderUrl()).build();
        String walletUrl = properties.getServices().getWalletUrl();
        this.wallets = walletUrl == null || walletUrl.isBlank() ? null : builder.clone().baseUrl(walletUrl).build();
        String notificationUrl = properties.getServices().getNotificationUrl();
        this.notifications = notificationUrl == null || notificationUrl.isBlank()
                ? null : builder.clone().baseUrl(notificationUrl).build();
        this.storeInternalApiKey = properties.getServices().getStoreInternalApiKey();
        this.notificationInternalApiKey = properties.getServices().getNotificationInternalApiKey();
        this.eurekaClient = eurekaClient;
        this.cartQuoteValidator = cartQuoteValidator;
    }

    public LoginTokens login(String username, String password) {
        return auth.post().uri("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", username, "password", password)).retrieve().body(LoginTokens.class);
    }

    public LoginTokens refresh(String refreshToken) {
        return auth.post().uri("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("refreshToken", refreshToken)).retrieve().body(LoginTokens.class);
    }

    public void logout(String accessToken) {
        auth.post().uri("/api/auth/logout").headers(headers -> bearer(headers, accessToken))
                .retrieve().toBodilessEntity();
    }

    public UserView register(RegistrationForm form) {
        return users.post().uri("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "username", form.getUsername(), "email", form.getEmail(),
                        "firstName", nullToEmpty(form.getFirstName()), "lastName", nullToEmpty(form.getLastName()),
                        "password", form.getPassword()))
                .retrieve().body(UserView.class);
    }

    public PageResponse<ProductView> products(String token, int page, int size, String query, String sort, boolean inStock) {
        String uri = UriComponentsBuilder.fromPath("/api/store/products")
                .queryParam("page", page).queryParam("size", size).queryParam("q", nullToEmpty(query))
                .queryParam("sort", sort).queryParamIfPresent("inStock", inStock ? java.util.Optional.of(true) : java.util.Optional.empty())
                .build().encode().toUriString();
        return store.get().uri(uri).headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ProductView product(String token, UUID id) {
        return store.get().uri("/api/store/products/{id}", id).headers(headers -> bearer(headers, token))
                .retrieve().body(ProductView.class);
    }

    public CartView quote(String token, Map<UUID, Integer> quantities) {
        List<Map<String, Object>> items = quantities.entrySet().stream()
                .map(entry -> Map.<String, Object>of("productId", entry.getKey(), "quantity", entry.getValue())).toList();
        QuoteResponse response = store.post().uri("/api/store/internal/products/quote").headers(headers -> {
                    bearer(headers, token);
                    headers.set("X-Store-Internal-Api-Key", storeInternalApiKey);
                })
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("items", items)).retrieve().body(QuoteResponse.class);
        List<QuoteItemView> quoted = response == null || response.items() == null ? List.of() : response.items();
        return cartQuoteValidator.validate(quantities, quoted);
    }

    public OrderView createOrder(String token, Map<UUID, Integer> quantities, UUID addressId, String idempotencyKey) {
        return createOrder(token, quantities, addressId, idempotencyKey, null);
    }

    public OrderView createOrder(String token, Map<UUID, Integer> quantities, UUID addressId, String idempotencyKey,
                                 Integer returnDays) {
        return createOrder(token, quantities, addressId, idempotencyKey, returnDays, null);
    }
    public OrderView createOrder(String token, Map<UUID, Integer> quantities, UUID addressId, String idempotencyKey,
                                 Integer returnDays, String courierNote) {
        List<Map<String, Object>> items = quantities.entrySet().stream()
                .map(entry -> Map.<String, Object>of("productId", entry.getKey(), "quantity", entry.getValue())).toList();
        java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("items", items);
        body.put("addressId", addressId);
        if (returnDays != null) {
            body.put("returnDays", returnDays);
        }
        if (courierNote != null && !courierNote.isBlank()) {
            body.put("courierNote", courierNote);
        }
        return orders.post().uri("/api/orders").headers(headers -> {
                    bearer(headers, token);
                    headers.set("Idempotency-Key", idempotencyKey);
                }).contentType(MediaType.APPLICATION_JSON)
                .body(body).retrieve().body(OrderView.class);
    }

    public java.util.List<ClosureView> closures(String token) {
        return store.get().uri("/api/store/admin/closures")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ClosureView addClosure(String token, java.time.LocalDate date, String reason) {
        java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("date", date == null ? null : date.toString());
        body.put("reason", reason == null ? "" : reason);
        return store.post().uri("/api/store/admin/closures")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(body)
                .retrieve().body(ClosureView.class);
    }

    public void removeClosure(String token, java.time.LocalDate date) {
        store.delete().uri("/api/store/admin/closures/{date}", date.toString())
                .headers(headers -> bearer(headers, token)).retrieve().toBodilessEntity();
    }

    public java.util.List<PriceChangeView> priceJournal(String token) {
        return store.get().uri("/api/store/admin/price-journal")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public List<ShopQuestionView> myQuestions(String token) {
        return orders.get().uri("/api/orders/me/questions")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ShopQuestionView askQuestion(String token, String subject, String body, String clientToken, UUID orderId) {
        java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("subject", subject);
        payload.put("body", body);
        payload.put("clientToken", clientToken);
        if (orderId != null) {
            payload.put("orderId", orderId);
        }
        return orders.post().uri("/api/orders/me/questions")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(payload)
                .retrieve().body(ShopQuestionView.class);
    }

    public List<ShopQuestionView> adminQuestions(String token) {
        return orders.get().uri("/api/orders/admin/questions")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ShopQuestionView replyQuestion(String token, UUID id, String reply) {
        return orders.post().uri("/api/orders/admin/questions/{id}/reply", id)
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("reply", reply == null ? "" : reply))
                .retrieve().body(ShopQuestionView.class);
    }

    public CheckoutSheetView saveCheckoutSheet(String token, java.util.Map<String, Object> body) {
        return orders.post().uri("/api/orders/me/checkout-sheets").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(CheckoutSheetView.class);
    }

    public List<CheckoutSheetView> adminCheckoutSheets(String token) {
        return orders.get().uri("/api/orders/admin/checkout-sheets")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public List<SavedProductView> savedProducts(String token) {
        return store.get().uri("/api/store/me/saved")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public SavedProductView saveProduct(String token, UUID productId) {
        return store.post().uri("/api/store/me/saved")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("productId", productId))
                .retrieve().body(SavedProductView.class);
    }

    public void removeSavedProduct(String token, UUID productId) {
        store.delete().uri("/api/store/me/saved/{productId}", productId)
                .headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    public List<RestockWatchView> restockWatches(String token) {
        return store.get().uri("/api/store/me/restock-watches")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public RestockWatchView watchRestock(String token, UUID productId) {
        return store.post().uri("/api/store/me/restock-watches")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("productId", productId))
                .retrieve().body(RestockWatchView.class);
    }

    public void removeRestockWatch(String token, UUID productId) {
        store.delete().uri("/api/store/me/restock-watches/{productId}", productId)
                .headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    public List<RestockWatchView> adminRestockWatches(String token) {
        return store.get().uri("/api/store/admin/restock-watches")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public List<ShelfPlaceView> shelfPlaces(String token) {
        return store.get().uri("/api/store/admin/shelf-places")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ShelfPlaceView setShelfPlace(String token, UUID productId, String code) {
        return store.put().uri("/api/store/admin/shelf-places")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("productId", productId, "code", code == null ? "" : code))
                .retrieve().body(ShelfPlaceView.class);
    }

    public CareLineView careLine(String token, UUID productId) {
        return store.get().uri("/api/store/admin/care-lines/{productId}", productId)
                .headers(headers -> bearer(headers, token)).retrieve().body(CareLineView.class);
    }

    public CareLineView publicCare(UUID productId) {
        return store.get().uri("/api/store/public/products/{id}/care", productId)
                .retrieve().body(CareLineView.class);
    }

    public CareLineView setCareLine(String token, UUID productId, String line) {
        return store.put().uri("/api/store/admin/care-lines")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("productId", productId, "line", line == null ? "" : line))
                .retrieve().body(CareLineView.class);
    }

    public List<PackNoteView> packNotes(String token) {
        return orders.get().uri("/api/orders/warehouse/pack-notes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public PackNoteView storePackNote(String token, UUID orderId, String note) {
        return orders.post().uri("/api/orders/warehouse/pack-notes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("orderId", orderId, "note", note == null ? "" : note))
                .retrieve().body(PackNoteView.class);
    }

    public List<DeliveryAttemptView> deliveryAttempts(String token) {
        return orders.get().uri("/api/orders/delivery/attempts")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public DeliveryAttemptView recordDeliveryAttempt(String token, UUID orderId, String reason) {
        return orders.post().uri("/api/orders/delivery/attempts")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("orderId", orderId, "reason", reason == null ? "" : reason))
                .retrieve().body(DeliveryAttemptView.class);
    }

    public List<AddressView> addresses(String token) {
        List<AddressView> body = users.get().uri("/api/users/me/addresses")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null ? List.of() : body;
    }

    public AddressView address(String token, UUID id) {
        return users.get().uri("/api/users/me/addresses/{id}", id)
                .headers(headers -> bearer(headers, token)).retrieve().body(AddressView.class);
    }

    public AddressView createAddress(String token, AddressForm form) {
        return users.post().uri("/api/users/me/addresses").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(addressBody(form)).retrieve().body(AddressView.class);
    }

    public AddressView updateAddress(String token, UUID id, AddressForm form) {
        return users.put().uri("/api/users/me/addresses/{id}", id).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(addressBody(form)).retrieve().body(AddressView.class);
    }

    public void deleteAddress(String token, UUID id) {
        users.delete().uri("/api/users/me/addresses/{id}", id).headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    private Map<String, Object> addressBody(AddressForm form) {
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("recipient", form.getRecipient());
        body.put("line1", form.getLine1());
        body.put("line2", form.getLine2() == null ? "" : form.getLine2());
        body.put("city", form.getCity());
        body.put("region", form.getRegion());
        body.put("postalCode", form.getPostalCode());
        body.put("phone", form.getPhone());
        body.put("country", "IR");
        body.put("defaultAddress", form.isDefaultAddress());
        return body;
    }

    public PageResponse<OrderView> myOrders(String token, int page, int size) {
        return orders.get().uri(uri("/api/orders/my-orders", page, size, Map.of()))
                .headers(headers -> bearer(headers, token)).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public OrderView order(String token, UUID id) {
        return orders.get().uri("/api/orders/{id}", id).headers(headers -> bearer(headers, token))
                .retrieve().body(OrderView.class);
    }

    public OrderView cancelOrder(String token, UUID id) {
        return orders.post().uri("/api/orders/{id}/cancel", id).headers(headers -> bearer(headers, token))
                .retrieve().body(OrderView.class);
    }

    public UserView profile(String token) {
        return users.get().uri("/api/users/me").headers(headers -> bearer(headers, token)).retrieve().body(UserView.class);
    }

    public UserView updateProfile(String token, ProfileForm form) {
        return users.patch().uri("/api/users/me").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of(
                        "email", form.getEmail(), "firstName", nullToEmpty(form.getFirstName()),
                        "lastName", nullToEmpty(form.getLastName()))).retrieve().body(UserView.class);
    }

    public void changePassword(String token, ChangePasswordForm form) {
        users.post().uri("/api/users/me/change-password").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of(
                        "currentPassword", form.getCurrentPassword(), "newPassword", form.getNewPassword()))
                .retrieve().toBodilessEntity();
    }

    public PageResponse<UserView> adminUsers(String token, int page, int size, String search) {
        return users.get().uri(uri("/api/users/admin", page, size, Map.of("search", nullToEmpty(search))))
                .headers(headers -> bearer(headers, token)).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public UserView adminUser(String token, UUID id) {
        return users.get().uri("/api/users/admin/{id}", id).headers(headers -> bearer(headers, token))
                .retrieve().body(UserView.class);
    }

    public UserView setUserStatus(String token, UUID id, boolean enabled) {
        return users.patch().uri("/api/users/admin/{id}/status", id).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("enabled", enabled)).retrieve().body(UserView.class);
    }

    public UserView setUserRoles(String token, UUID id, Set<String> roles) {
        Set<String> prefixed = roles.stream().map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role).collect(java.util.stream.Collectors.toUnmodifiableSet());
        return users.put().uri("/api/users/admin/{id}/roles", id).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("roles", prefixed)).retrieve().body(UserView.class);
    }

    public PageResponse<ProductView> adminProducts(String token, int page, int size, String search) {
        String uri = UriComponentsBuilder.fromPath("/api/store/admin/products").queryParam("page", page)
                .queryParam("size", size).queryParam("q", nullToEmpty(search)).build().encode().toUriString();
        return store.get().uri(uri).headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public ProductView adminProduct(String token, UUID id) {
        return store.get().uri("/api/store/admin/products/{id}", id).headers(headers -> bearer(headers, token))
                .retrieve().body(ProductView.class);
    }

    public java.util.List<CategoryView> categories(String token) {
        java.util.List<CategoryView> categories = store.get().uri("/api/store/admin/categories")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return categories == null ? java.util.List.of() : categories;
    }

    public CategoryView createCategory(String token, String name) {
        return store.post().uri("/api/store/admin/categories").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(java.util.Map.of("name", name))
                .retrieve().body(CategoryView.class);
    }

    public PictureView uploadPicture(String token, UUID productId, String contentType, byte[] bytes) {
        return store.post().uri("/api/store/admin/products/{id}/pictures", productId)
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.parseMediaType(contentType))
                .body(bytes)
                .retrieve().body(PictureView.class);
    }

    public PictureBytes productPicture(String token, UUID productId, UUID pictureId) {
        ResponseEntity<byte[]> response = store.get()
                .uri("/api/store/products/{id}/pictures/{pictureId}", productId, pictureId)
                .headers(headers -> bearer(headers, token))
                .retrieve().toEntity(byte[].class);
        MediaType type = response.getHeaders().getContentType();
        return new PictureBytes(type == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : type.toString(),
                response.getBody());
    }

    public StockReceiptView receiveStock(String token, UUID productId, int quantity, String reason, String idempotencyKey) {
        return store.post().uri("/api/store/admin/inventory/{id}/receipts", productId)
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("quantity", quantity, "reason", reason, "idempotencyKey", idempotencyKey))
                .retrieve().body(StockReceiptView.class);
    }

    public ProductView createProduct(String token, ProductForm form) {
        return store.post().uri("/api/store/admin/products").headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(productBody(form)).retrieve().body(ProductView.class);
    }

    public ProductView updateProduct(String token, UUID id, ProductForm form) {
        return store.put().uri("/api/store/admin/products/{id}", id).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(productBody(form)).retrieve().body(ProductView.class);
    }

    public ProductView setProductActive(String token, UUID id, boolean active) {
        return store.patch().uri("/api/store/admin/products/{id}/activation", id).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("active", active)).retrieve().body(ProductView.class);
    }

    public PageResponse<InventoryView> inventory(String token, int page, int size, String search) {
        return store.get().uri(uri("/api/store/admin/inventory", page, size, Map.of("q", nullToEmpty(search))))
                .headers(headers -> bearer(headers, token)).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public InventoryView updateInventory(String token, UUID productId, int quantity) {
        return store.put().uri("/api/store/admin/inventory/{id}", productId).headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("quantity", quantity)).retrieve().body(InventoryView.class);
    }

    public PageResponse<OrderView> adminOrders(String token, int page, int size, String status, String search) {
        Map<String, String> filters = new java.util.LinkedHashMap<>();
        filters.put("status", nullToEmpty(status));
        filters.put("search", nullToEmpty(search));
        return orders.get().uri(uri("/api/orders/admin", page, size, filters))
                .headers(headers -> bearer(headers, token)).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public OrderView fulfillmentOrder(String token, UUID id) {
        return orders.get().uri("/api/orders/fulfillment/{id}", id)
                .headers(headers -> bearer(headers, token))
                .retrieve().body(OrderView.class);
    }

    public PageResponse<OrderView> fulfillmentOrders(String token, int page, int size, String status) {
        if (!Set.of("CONFIRMED", "PACKAGED", "SHIPPED").contains(status)) {
            throw new IllegalArgumentException("Unsupported fulfillment queue status: " + status);
        }
        return orders.get().uri(uri("/api/orders/fulfillment", page, size, Map.of("status", status)))
                .headers(headers -> bearer(headers, token)).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public void requestReturn(String token, UUID id) {
        orders.post().uri("/api/orders/{id}/return", id).headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    public void acceptReturn(String token, UUID id) {
        orders.post().uri("/api/orders/{id}/return/accept", id).headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    public void rejectReturn(String token, UUID id) {
        orders.post().uri("/api/orders/{id}/return/reject", id).headers(headers -> bearer(headers, token))
                .retrieve().toBodilessEntity();
    }

    public List<ReturnQueueView> requestedReturns(String token) {
        List<ReturnQueueView> body = orders.get().uri("/api/orders/returns/requested")
                .headers(headers -> bearer(headers, token))
                .retrieve().body(new ParameterizedTypeReference<>() { });
        return body == null ? List.of() : List.copyOf(body);
    }

    public ReturnView orderReturn(String token, UUID id) {
        return orders.get().uri("/api/orders/{id}/return", id)
                .headers(headers -> bearer(headers, token))
                .retrieve().body(ReturnView.class);
    }

    public OrderView packOrder(String token, UUID id) {
        return orders.post().uri("/api/orders/{id}/pack", id).headers(headers -> bearer(headers, token))
                .retrieve().body(OrderView.class);
    }

    public OrderView shipOrder(String token, UUID id, String trackingReference) {
        RestClient.RequestBodySpec request = orders.post().uri("/api/orders/{id}/ship", id)
                .headers(headers -> bearer(headers, token));
        if (trackingReference != null && !trackingReference.isBlank()) {
            return request.contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("trackingReference", trackingReference.trim()))
                    .retrieve().body(OrderView.class);
        }
        return request.retrieve().body(OrderView.class);
    }

    public OrderView deliverOrder(String token, UUID id) {
        return orders.post().uri("/api/orders/{id}/deliver", id).headers(headers -> bearer(headers, token))
                .retrieve().body(OrderView.class);
    }

    public List<OrderHistoryView> orderHistory(String token, UUID id) {
        List<OrderHistoryView> history = orders.get().uri("/api/orders/{id}/history", id)
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return history == null ? List.of() : List.copyOf(history);
    }

    public ServiceStatusView health(String baseName, RestClient client) {
        try {
            Map<?, ?> result = client.get().uri("/actuator/health").retrieve().body(Map.class);
            boolean up = result != null && "UP".equals(result.get("status"));
            return new ServiceStatusView(baseName, up, up ? "Available" : "Degraded");
        } catch (Exception ignored) {
            return new ServiceStatusView(baseName, false, "Unavailable");
        }
    }

    /**
     * Probes the four backends at the same time. Run one after another, an unreachable service costs the caller a
     * full connect-plus-read timeout before the next probe even starts, so the admin dashboard - which renders this
     * on every load - stalled for the sum of all four. Overlapping them makes the worst case one timeout instead of
     * four. Each probe already swallows its own failure, so no task can break the others.
     */
    public List<ServiceStatusView> serviceHealth() {
        Map<String, String> callerContext = MDC.getCopyOfContextMap();
        List<ServiceStatusView> probed;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<ServiceStatusView>> probes = Stream.of(
                            Map.entry("Authentication + Redis", auth),
                            Map.entry("Users + PostgreSQL", users),
                            Map.entry("Store + PostgreSQL/Kafka", store),
                            Map.entry("Orders + PostgreSQL/Kafka", orders))
                    .map(probe -> CompletableFuture.supplyAsync(
                            () -> healthWithContext(probe.getKey(), probe.getValue(), callerContext), executor))
                    .toList();
            probed = probes.stream().map(CompletableFuture::join).toList();
        }
        List<ServiceStatusView> statuses = new java.util.ArrayList<>();
        statuses.add(registryHealth());
        statuses.add(new ServiceStatusView("Web UI + Redis session", true, "Available"));
        statuses.addAll(probed);
        return List.copyOf(statuses);
    }

    /**
     * The correlation ID lives in a plain thread local, so a probe running off the request thread would otherwise
     * mint a fresh one and the backend access logs would no longer join up with the dashboard request.
     */
    private ServiceStatusView healthWithContext(String baseName, RestClient client, Map<String, String> context) {
        if (context == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(context);
        }
        try {
            return health(baseName, client);
        } finally {
            MDC.clear();
        }
    }

    public TopupStartView startTopup(String token, long amountRials, String idempotencyKey) {
        return wallets.post().uri("/api/wallets/me/topups")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("amountRials", amountRials, "idempotencyKey", idempotencyKey))
                .retrieve().body(TopupStartView.class);
    }

    public TopupChargeView completeTopup(String token, UUID intentId, String authority, String rawStatus,
                                         long reportedAmountRials) {
        return wallets.post().uri("/api/wallets/me/topups/callback")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("intentId", intentId, "authority", authority, "rawStatus", rawStatus,
                        "reportedAmountRials", reportedAmountRials))
                .retrieve().body(TopupChargeView.class);
    }

    public WalletEntryView creditWallet(String token, UUID userId, long amount, String reason, String idempotencyKey) {
        return wallets.post().uri("/api/wallets/{userId}/credits", userId)
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("amount", amount, "reason", reason, "idempotencyKey", idempotencyKey))
                .retrieve().body(WalletEntryView.class);
    }

    public List<WalletEntryView> walletEntries(String token, UUID userId) {
        return wallets.get().uri("/api/wallets/{userId}/entries", userId)
                .headers(headers -> bearer(headers, token))
                .retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public WalletBalanceView walletBalance(String token, UUID userId) {
        try {
            return wallets.get().uri("/api/wallets/{userId}/balance", userId)
                    .headers(headers -> bearer(headers, token))
                    .retrieve().body(WalletBalanceView.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                return null;
            }
            throw exception;
        }
    }

    public WalletBalanceView myWalletBalance(String token) {
        try {
            return wallets.get().uri("/api/wallets/me/balance")
                    .headers(headers -> bearer(headers, token))
                    .retrieve().body(WalletBalanceView.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                return null;
            }
            throw exception;
        }
    }

    public List<WalletEntryView> myWalletEntries(String token) {
        return wallets.get().uri("/api/wallets/me/entries")
                .headers(headers -> bearer(headers, token))
                .retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public List<OpenHoldView> myOpenHolds(String token) {
        List<OpenHoldView> body = wallets.get().uri("/api/wallets/me/holds")
                .headers(headers -> bearer(headers, token))
                .retrieve().body(new ParameterizedTypeReference<>() { });
        return body == null ? List.of() : List.copyOf(body);
    }

    public PageResponse<MailSendView> mailSends(int page, int size) {
        requireMailDesk();
        PageResponse<MailSendView> body = notifications.get()
                .uri(uri("/api/admin/mail-sends", page, size, Map.of()))
                .headers(headers -> headers.set("X-Internal-Api-Key", notificationInternalApiKey))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null ? PageResponse.empty(page, size) : body;
    }

    public int retryFailedMail() {
        requireMailDesk();
        MailRetryView body = notifications.post().uri("/api/admin/mail-sends/retry")
                .headers(headers -> headers.set("X-Internal-Api-Key", notificationInternalApiKey))
                .retrieve()
                .body(MailRetryView.class);
        return body == null ? 0 : body.sent();
    }

    public MailCountsView mailCounts() {
        requireMailDesk();
        MailCountsView body = notifications.get().uri("/api/admin/mail-sends/counts")
                .headers(headers -> headers.set("X-Internal-Api-Key", notificationInternalApiKey))
                .retrieve()
                .body(MailCountsView.class);
        return body == null ? new MailCountsView(0, 0) : body;
    }

    public List<MailKindCountView> mailKinds() {
        requireMailDesk();
        List<MailKindCountView> body = notifications.get().uri("/api/admin/mail-sends/kinds")
                .headers(headers -> headers.set("X-Internal-Api-Key", notificationInternalApiKey))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null ? List.of() : List.copyOf(body);
    }

    public InvoiceCopyPageView invoiceCopies(String token) {
        InvoiceCopyPageView body = orders.get().uri("/api/admin/invoice-copies")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(InvoiceCopyPageView.class);
        return body == null ? InvoiceCopyPageView.empty() : body;
    }

    public InvoiceCopyPageView myInvoiceCopies(String token) {
        InvoiceCopyPageView body = orders.get().uri("/api/invoices/mine")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(InvoiceCopyPageView.class);
        return body == null ? InvoiceCopyPageView.empty() : body;
    }

    public CarrierRejectionPageView carrierRejections(String token) {
        CarrierRejectionPageView body = orders.get().uri("/api/admin/carrier-rejections")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(CarrierRejectionPageView.class);
        return body == null ? CarrierRejectionPageView.empty() : body;
    }

    public StatusHistoryPageView statusHistory(String token) {
        StatusHistoryPageView body = orders.get().uri("/api/admin/status-history")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(StatusHistoryPageView.class);
        return body == null ? StatusHistoryPageView.empty() : body;
    }

    public ReconciliationReportView reconciliation(String token) {
        ReconciliationReportView body = orders.get().uri("/api/admin/reconciliation")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(ReconciliationReportView.class);
        return body == null ? new ReconciliationReportView(List.of()) : body;
    }

    public int runReconciliation(String token) {
        java.util.Map<String, Integer> body = orders.post().uri("/api/admin/reconciliation/run")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        if (body == null || body.get("acted") == null) {
            return 0;
        }
        return body.get("acted");
    }

    public TaxRateView taxRate(String token) {
        TaxRateView body = orders.get().uri("/api/admin/tax-rates")
                .headers(headers -> bearer(headers, token))
                .retrieve().body(TaxRateView.class);
        return body == null ? new TaxRateView("IR", 0) : body;
    }

    public List<TaxRateChangeView> taxRateHistory(String token) {
        List<TaxRateChangeView> body = orders.get().uri("/api/admin/tax-rates/history")
                .headers(headers -> bearer(headers, token))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null ? List.of() : List.copyOf(body);
    }

    public TaxRateView setTaxRate(String token, int rateBps) {
        return orders.post().uri("/api/admin/tax-rates")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("rateBps", rateBps))
                .retrieve().body(TaxRateView.class);
    }

    public PageResponse<StockReceiptView> stockReceipts(String token, int page, int size) {
        return store.get().uri(uri("/api/store/admin/receipts", page, size, Map.of()))
                .headers(headers -> bearer(headers, token))
                .retrieve().body(new ParameterizedTypeReference<>() { });
    }

    private ServiceStatusView registryHealth() {
        try {
            EurekaClient client = eurekaClient.getIfAvailable();
            boolean available = client != null && client.getApplications() != null
                    && !client.getApplications().getRegisteredApplications().isEmpty();
            return new ServiceStatusView("Eureka registry", available,
                    available ? "Registry cache available" : "Registry unavailable");
        } catch (RuntimeException ignored) {
            return new ServiceStatusView("Eureka registry", false, "Registry unavailable");
        }
    }

    public java.util.List<com.orderprocessing.webui.dto.ParcelCountView> parcelCounts(String token) {
        return orders.get().uri("/api/orders/warehouse/parcel-counts")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.ParcelCountView storeParcelCount(String token, java.util.UUID orderId, Integer pieces) {
        return orders.post().uri("/api/orders/warehouse/parcel-counts")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "pieces", pieces == null ? 0 : pieces))
                .retrieve().body(com.orderprocessing.webui.dto.ParcelCountView.class);
    }


    public java.util.List<com.orderprocessing.webui.dto.ProductWeightView> productWeights(String token) {
        return store.get().uri("/api/store/admin/weights")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.ProductWeightView setProductWeight(String token, java.util.UUID productId, String grams) {
        return store.put().uri("/api/store/admin/weights")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("productId", productId, "grams", grams == null ? "" : grams))
                .retrieve().body(com.orderprocessing.webui.dto.ProductWeightView.class);
    }


    public com.orderprocessing.webui.dto.ProductWeightView publicWeight(java.util.UUID productId) {
        com.orderprocessing.webui.dto.ProductWeightView body = store.get()
                .uri("/api/store/public/products/{id}/weight", productId)
                .retrieve().body(com.orderprocessing.webui.dto.ProductWeightView.class);
        return body == null ? new com.orderprocessing.webui.dto.ProductWeightView(productId, 0, false) : body;
    }


    public java.util.List<com.orderprocessing.webui.dto.DamageReportView> damageReports(String token) {
        return orders.get().uri("/api/orders/admin/damage-reports")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }


    public java.util.List<com.orderprocessing.webui.dto.DamageReportView> myDamageReports(String token) {
        return orders.get().uri("/api/orders/me/damage-reports")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.DamageReportView reportDamage(String token, java.util.UUID orderId, String reason) {
        return orders.post().uri("/api/orders/me/damage-reports")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "reason", reason == null ? "" : reason))
                .retrieve().body(com.orderprocessing.webui.dto.DamageReportView.class);
    }


    public java.util.List<com.orderprocessing.webui.dto.ShiftNoteView> shiftNotes(String token) {
        return orders.get().uri("/api/orders/warehouse/shift-notes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.ShiftNoteView storeShiftNote(String token, java.time.LocalDate date, String note) {
        return orders.post().uri("/api/orders/warehouse/shift-notes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("date", date == null ? "" : date.toString(), "note", note == null ? "" : note))
                .retrieve().body(com.orderprocessing.webui.dto.ShiftNoteView.class);
    }


    public java.util.List<com.orderprocessing.webui.dto.ReorderPointView> reorderPoints(String token) {
        return store.get().uri("/api/store/admin/reorder-points")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.ReorderPointView setReorderPoint(String token, java.util.UUID productId, String units) {
        return store.put().uri("/api/store/admin/reorder-points")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("productId", productId, "units", units == null ? "" : units))
                .retrieve().body(com.orderprocessing.webui.dto.ReorderPointView.class);
    }



    public java.util.List<com.orderprocessing.webui.dto.BoxSizeView> boxSizes(String token) {
        return orders.get().uri("/api/orders/warehouse/box-sizes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.BoxSizeView storeBoxSize(String token, java.util.UUID orderId, String boxSize) {
        return orders.post().uri("/api/orders/warehouse/box-sizes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "boxSize", boxSize == null ? "" : boxSize))
                .retrieve().body(com.orderprocessing.webui.dto.BoxSizeView.class);
    }



    public java.util.List<com.orderprocessing.webui.dto.WarrantyDaysView> warranties(String token) {
        return store.get().uri("/api/store/admin/warranties")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.WarrantyDaysView setWarrantyDays(String token, java.util.UUID productId, String days) {
        return store.put().uri("/api/store/admin/warranties")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("productId", productId, "days", days == null ? "" : days))
                .retrieve().body(com.orderprocessing.webui.dto.WarrantyDaysView.class);
    }



    public java.util.List<com.orderprocessing.webui.dto.GiftNoteView> myGiftNotes(String token) {
        return orders.get().uri("/api/orders/me/gift-notes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.GiftNoteView storeGiftNote(String token, java.util.UUID orderId, String note) {
        return orders.post().uri("/api/orders/me/gift-notes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "note", note == null ? "" : note))
                .retrieve().body(com.orderprocessing.webui.dto.GiftNoteView.class);
    }

    public java.util.List<com.orderprocessing.webui.dto.GiftNoteView> giftNotes(String token) {
        return orders.get().uri("/api/orders/admin/gift-notes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }



    public java.util.List<com.orderprocessing.webui.dto.PickupCodeView> pickupCodes(String token) {
        return orders.get().uri("/api/orders/warehouse/pickup-codes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.PickupCodeView storePickupCode(String token, java.util.UUID orderId, String code) {
        return orders.post().uri("/api/orders/warehouse/pickup-codes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "code", code == null ? "" : code))
                .retrieve().body(com.orderprocessing.webui.dto.PickupCodeView.class);
    }

    public java.util.List<com.orderprocessing.webui.dto.PickupCodeView> myPickupCodes(String token) {
        return orders.get().uri("/api/orders/me/pickup-codes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }



    public java.util.List<com.orderprocessing.webui.dto.ShelfLabelView> shelfLabels(String token) {
        return store.get().uri("/api/store/admin/shelf-labels")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.ShelfLabelView setShelfLabel(String token, java.util.UUID productId, String label) {
        return store.put().uri("/api/store/admin/shelf-labels")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("productId", productId, "label", label == null ? "" : label))
                .retrieve().body(com.orderprocessing.webui.dto.ShelfLabelView.class);
    }



    public com.orderprocessing.webui.dto.QuietHourView quietHour(String token) {
        return store.get().uri("/api/store/admin/quiet-hour")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(com.orderprocessing.webui.dto.QuietHourView.class);
    }

    public com.orderprocessing.webui.dto.QuietHourView setQuietHour(String token, String hour) {
        return store.put().uri("/api/store/admin/quiet-hour")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("hour", hour == null ? "" : hour))
                .retrieve().body(com.orderprocessing.webui.dto.QuietHourView.class);
    }


    public java.util.List<com.orderprocessing.webui.dto.PreparationDaysView> preparationDays(String token) {
        return store.get().uri("/api/store/admin/preparation-days")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.PreparationDaysView setPreparationDays(String token, java.util.UUID productId, String days) {
        return store.put().uri("/api/store/admin/preparation-days")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("productId", productId, "days", days == null ? "" : days))
                .retrieve().body(com.orderprocessing.webui.dto.PreparationDaysView.class);
    }

    public java.util.List<com.orderprocessing.webui.dto.DoorCodeView> myDoorCodes(String token) {
        return orders.get().uri("/api/orders/me/door-codes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.DoorCodeView storeDoorCode(String token, java.util.UUID orderId, String code) {
        return orders.post().uri("/api/orders/me/door-codes")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "code", code == null ? "" : code))
                .retrieve().body(com.orderprocessing.webui.dto.DoorCodeView.class);
    }

    public com.orderprocessing.webui.dto.OpenHourView openHour(String token) {
        return store.get().uri("/api/store/admin/open-hour")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(com.orderprocessing.webui.dto.OpenHourView.class);
    }

    public com.orderprocessing.webui.dto.OpenHourView setOpenHour(String token, String hour) {
        return store.put().uri("/api/store/admin/open-hour")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("hour", hour == null ? "" : hour))
                .retrieve().body(com.orderprocessing.webui.dto.OpenHourView.class);
    }

    public java.util.List<com.orderprocessing.webui.dto.AskForNameView> askForNames(String token) {
        return orders.get().uri("/api/orders/delivery/ask-for")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public com.orderprocessing.webui.dto.AskForNameView storeAskForName(String token, java.util.UUID orderId, String name) {
        return orders.post().uri("/api/orders/delivery/ask-for")
                .headers(headers -> bearer(headers, token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(java.util.Map.of("orderId", orderId, "name", name == null ? "" : name))
                .retrieve().body(com.orderprocessing.webui.dto.AskForNameView.class);
    }



    public java.util.List<com.orderprocessing.webui.dto.DoorCodeView> doorCodes(String token) {
        return orders.get().uri("/api/orders/delivery/door-codes")
                .headers(headers -> bearer(headers, token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }



    private static String uri(String path, int page, int size, Map<String, String> filters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath(path).queryParam("page", page).queryParam("size", size);
        filters.forEach((key, value) -> { if (value != null && !value.isBlank()) builder.queryParam(key, value); });
        return builder.build().encode().toUriString();
    }

    private static Map<String, Object> productBody(ProductForm form) {
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("name", form.getName()); body.put("sku", form.getSku()); body.put("description", form.getDescription());
        body.put("price", form.getPrice()); body.put("categoryId", form.getCategoryId()); body.put("active", form.isActive());
        return body;
    }

    private void requireMailDesk() {
        if (notifications == null || notificationInternalApiKey == null || notificationInternalApiKey.isBlank()) {
            throw new IllegalStateException("Mail desk is not configured");
        }
    }

    private static void bearer(HttpHeaders headers, String token) { headers.setBearerAuth(token); }
    private static String nullToEmpty(String value) { return value == null ? "" : value; }
    private record QuoteResponse(List<QuoteItemView> items) { }
}
