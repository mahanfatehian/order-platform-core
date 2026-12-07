package com.orderprocessing.webui;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.client.PlatformClient;
import com.orderprocessing.webui.controller.CheckoutController;
import com.orderprocessing.webui.dto.*;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.exception.SessionExpiredException;
import com.orderprocessing.webui.service.UiAuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.session.store-type=none",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.session.SessionAutoConfiguration",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false",
        "spring.data.redis.repositories.enabled=false",
        "app.security.jwt-secret=test-only-jwt-secret-that-is-long-enough-012345678901234567890123456789",
        "app.services.auth-url=http://localhost:18081",
        "app.services.user-url=http://localhost:18082",
        "app.services.store-url=http://localhost:18083",
        "app.services.order-url=http://localhost:18084",
        "app.services.store-internal-api-key=test-only-store-internal-key-0123456789",
        "spring.data.redis.password=test-only"
})
@AutoConfigureMockMvc
class WebUiMvcTest {
    private static final UUID PRODUCT_ID = UUID.fromString("aaaaaaaa-1111-1111-1111-111111111111");
    private static final UUID ORDER_ID = UUID.fromString("bbbbbbbb-1111-1111-1111-111111111111");
    private static final UUID USER_ID = UUID.fromString("cccccccc-1111-1111-1111-111111111111");
    @Autowired MockMvc mvc;
    @MockBean AuthenticatedPlatformClient authenticatedClient;
    @MockBean PlatformClient platformClient;
    @MockBean UiAuthenticationService authenticationService;

    @BeforeEach
    void defaults() {
        Instant now = Instant.parse("2026-01-02T03:04:05Z");
        ProductView product = new ProductView(PRODUCT_ID, "Signal Lamp", "A test product", "SIG-001",
                new BigDecimal("29.90"), "OTHER", true, 12, now, now, null, null);
        QuoteItemView quoteItem = new QuoteItemView(PRODUCT_ID, product.name(), product.price(), true, 2, 12, true);
        CartView cart = new CartView(List.of(quoteItem), new BigDecimal("59.80"), true);
        OrderItemView orderItem = new OrderItemView(UUID.randomUUID(), PRODUCT_ID, product.name(), product.price(), 2,
                new BigDecimal("59.80"));
        OrderView order = new OrderView(ORDER_ID, USER_ID, "PENDING", new BigDecimal("59.80"), null,
                List.of(orderItem), now, now, true);
        UserView userView = new UserView(USER_ID, "customer", "customer@example.test", "Casey", "Customer",
                true, true, Set.of("ROLE_USER"), now, now);
        InventoryView inventoryView = new InventoryView(PRODUCT_ID, product.name(), product.sku(), 20, 8, 12, now);

        when(authenticatedClient.products(anyInt(), anyInt(), anyString(), anyString(), anyBoolean()))
                .thenReturn(PageResponse.empty(0, 12));
        when(authenticatedClient.product(any())).thenReturn(product);
        when(authenticatedClient.quote(anyMap())).thenReturn(cart);
        when(authenticatedClient.myWalletBalance()).thenReturn(new WalletBalanceView(USER_ID, "IRR", 100000, 100000, 0));
        when(authenticatedClient.addresses()).thenReturn(List.of(new AddressView(
                UUID.fromString("dddddddd-1111-1111-1111-111111111111"), USER_ID, "Ada Lovelace",
                "12 Enghelab", null, "Tehran", "Tehran", "1136912345", "02112345678", "IR", true)));
        when(authenticatedClient.myOrders(anyInt(), anyInt())).thenReturn(new PageResponse<>(List.of(order), 0, 10, 1, 1, true, true));
        when(authenticatedClient.order(any())).thenReturn(order);
        when(authenticatedClient.profile()).thenReturn(userView);
        when(authenticatedClient.adminUser(any())).thenReturn(userView);
        when(authenticatedClient.adminUsers(anyInt(), anyInt(), anyString())).thenReturn(new PageResponse<>(List.of(userView), 0, 20, 1, 1, true, true));
        when(authenticatedClient.adminProducts(anyInt(), anyInt(), anyString())).thenReturn(new PageResponse<>(List.of(product), 0, 20, 1, 1, true, true));
        when(authenticatedClient.adminProduct(any())).thenReturn(product);
        when(authenticatedClient.inventory(anyInt(), anyInt(), anyString())).thenReturn(new PageResponse<>(List.of(inventoryView), 0, 20, 1, 1, true, true));
        when(authenticatedClient.adminOrders(anyInt(), anyInt(), anyString(), anyString())).thenReturn(new PageResponse<>(List.of(order), 0, 20, 1, 1, true, true));
        when(authenticatedClient.fulfillmentOrders(anyInt(), anyInt(), anyString()))
                .thenReturn(new PageResponse<>(List.of(order), 0, 20, 1, 1, true, true));
        when(authenticatedClient.orderHistory(any())).thenReturn(List.of());
        when(authenticatedClient.serviceHealth()).thenReturn(List.of());
    }

    @Test
    void unauthenticatedApplicationRequestRedirectsToLogin() throws Exception {
        mvc.perform(get("/app")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginTemplateRendersWithoutExposingBrowserTokenStorage() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("ORDER_PLATFORM_SESSION"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Sign in to order/flow")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("accessToken"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("refreshToken"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("id=\"appSidebar\""))));
    }

    @Test
    void loginMutationRequiresCsrf() throws Exception {
        mvc.perform(post("/login").param("username", "customer").param("password", "password"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutExplicitlyExpiresTheBrowserSessionCookie() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("logout-sentinel", "present");

        mvc.perform(post("/logout").with(user("customer").roles("USER")).with(csrf()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(cookie().maxAge("ORDER_PLATFORM_SESSION", 0))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("SameSite=Lax")));

        org.assertj.core.api.Assertions.assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void logoutKeepsTheSessionReusableWhenRevocationIsUnavailable() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("logout-sentinel", "present");
        doThrow(new ResourceAccessException("auth service unavailable"))
                .when(authenticationService).logoutCurrentSession();

        mvc.perform(post("/logout").with(user("customer").roles("USER")).with(csrf()).session(session))
                .andExpect(status().isServiceUnavailable())
                .andExpect(cookie().doesNotExist("ORDER_PLATFORM_SESSION"));

        org.assertj.core.api.Assertions.assertThat(session.isInvalid()).isFalse();
        org.assertj.core.api.Assertions.assertThat(session.getAttribute("logout-sentinel")).isEqualTo("present");
    }

    @Test
    void customerCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin").with(user("customer").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void fulfillmentRoutesEnforceDedicatedRolesAndKeepWorkersOutOfCustomerPages() throws Exception {
        mvc.perform(get("/admin/warehouse").with(user("customer").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/delivery").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/app").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/app/profile").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(status().isOk());
        mvc.perform(get("/app/profile").with(user("delivery_driver").roles("DELIVERY")))
                .andExpect(status().isOk());
    }

    @Test
    void fulfillmentMutationsAreRoutedOnlyForTheCorrectOperatorRole() throws Exception {
        mvc.perform(post("/admin/warehouse/orders/{id}/pack", ORDER_ID)
                        .with(user("warehouse_worker").roles("WAREHOUSE")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/warehouse"));
        verify(authenticatedClient).packOrder(ORDER_ID);

        mvc.perform(post("/admin/delivery/orders/{id}/ship", ORDER_ID)
                        .param("trackingReference", "DEMO-TRACK-1001")
                        .with(user("delivery_driver").roles("DELIVERY")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/delivery"));
        verify(authenticatedClient).shipOrder(ORDER_ID, "DEMO-TRACK-1001");

        mvc.perform(post("/admin/warehouse/orders/{id}/pack", ORDER_ID)
                        .with(user("delivery_driver").roles("DELIVERY")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void theInTransitLaneOffersTrackingOnlyWhileTheReferenceIsStillBlank() throws Exception {
        Instant now = Instant.parse("2026-01-02T03:04:05Z");
        OrderView untracked = new OrderView(ORDER_ID, USER_ID, "SHIPPED", new BigDecimal("59.80"), null,
                List.of(), now, now, false, null);
        OrderView tracked = new OrderView(UUID.randomUUID(), USER_ID, "SHIPPED", new BigDecimal("59.80"), null,
                List.of(), now, now, false, "TRACK-9");
        when(authenticatedClient.fulfillmentOrders(anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq("PACKAGED")))
                .thenReturn(PageResponse.empty(0, 20));
        when(authenticatedClient.fulfillmentOrders(anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq("SHIPPED")))
                .thenReturn(new PageResponse<>(List.of(untracked, tracked), 0, 20, 2, 1, true, true));

        mvc.perform(get("/admin/delivery").with(user("delivery_driver").roles("DELIVERY")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "/admin/delivery/orders/" + ORDER_ID + "/tracking")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Tracking TRACK-9")));
    }

    @Test
    void fulfillmentQueuesCountASingleUnitInTheSingular() throws Exception {
        Instant now = Instant.parse("2026-01-02T03:04:05Z");
        OrderView single = new OrderView(ORDER_ID, USER_ID, "CONFIRMED", new BigDecimal("29.90"), null,
                List.of(new OrderItemView(UUID.randomUUID(), PRODUCT_ID, "Signal Lamp", new BigDecimal("29.90"), 1,
                        new BigDecimal("29.90"))), now, now, true);
        OrderView pair = new OrderView(UUID.randomUUID(), USER_ID, "CONFIRMED", new BigDecimal("59.80"), null,
                List.of(new OrderItemView(UUID.randomUUID(), PRODUCT_ID, "Signal Lamp", new BigDecimal("29.90"), 2,
                        new BigDecimal("59.80"))), now, now, true);
        when(authenticatedClient.fulfillmentOrders(anyInt(), anyInt(), anyString()))
                .thenReturn(new PageResponse<>(List.of(single, pair), 0, 20, 2, 1, true, true));

        mvc.perform(get("/admin/warehouse").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">1 unit<")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">2 units<")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("1 units"))));
        mvc.perform(get("/admin/delivery").with(user("delivery_driver").roles("DELIVERY")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">1 unit<")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">2 units<")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("1 units"))));
    }

    @Test
    void homeRedirectsEachPersonaToItsOwnWorkspace() throws Exception {
        mvc.perform(get("/").with(user("warehouse_worker").roles("WAREHOUSE")))
                .andExpect(redirectedUrl("/admin/warehouse"));
        mvc.perform(get("/").with(user("delivery_driver").roles("DELIVERY")))
                .andExpect(redirectedUrl("/admin/delivery"));
        mvc.perform(get("/").with(user("admin").roles("ADMIN")))
                .andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/").with(user("customer").roles("USER")))
                .andExpect(redirectedUrl("/app"));
    }

    @Test
    void backendOwnershipDenialRendersTheSanitizedForbiddenPage() throws Exception {
        UUID foreignOrderId = UUID.fromString("dddddddd-1111-1111-1111-111111111111");
        when(authenticatedClient.order(foreignOrderId)).thenThrow(new BackendClientException(
                HttpStatus.FORBIDDEN, "FORBIDDEN", "Order belongs to another user", Map.of()));

        mvc.perform(get("/app/orders/{id}", foreignOrderId).with(user("customer").roles("USER")))
                .andExpect(status().isForbidden())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("This workspace is restricted")));
    }

    @Test
    void authenticatedDashboardRendersWhenBackendsAreAvailable() throws Exception {
        mvc.perform(get("/app").with(user("customer").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome back, customer")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Recent orders")));
    }

    @Test
    void adminDashboardRendersForAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Platform administration")));
    }

    @Test
    void catalogHtmxRequestReturnsOnlyGridFragment() throws Exception {
        mvc.perform(get("/app/catalog").header("HX-Request", "true").with(user("customer").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No matching products")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Product catalog</h1>"))));
    }

    @Test
    void htmxSessionExpiryReturnsUnauthorizedWithoutSwappingTheLoginDocument() throws Exception {
        when(authenticatedClient.order(ORDER_ID)).thenThrow(
                new SessionExpiredException("Session expired", new IllegalStateException("refresh rejected")));

        mvc.perform(get("/app/orders/{id}/status", ORDER_ID)
                        .header("HX-Request", "true")
                        .with(user("customer").roles("USER")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("HX-Redirect", "/login"))
                .andExpect(content().string(""));
    }

    @Test
    void customerTemplatesRenderWithServerData() throws Exception {
        var customer = user("customer").roles("USER");
        mvc.perform(get("/app/catalog/{id}", PRODUCT_ID).with(customer)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Signal Lamp")));
        mvc.perform(get("/app/orders").with(customer)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("My orders")));
        mvc.perform(get("/app/orders/{id}", ORDER_ID).with(customer)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Live updates every 3 seconds")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "hx-get=\"/app/orders/" + ORDER_ID + "/status\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("No orders yet"))));
        mvc.perform(get("/app/profile").with(customer)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("customer@example.test")));
    }

    @Test
    void aChangePasswordPostMissingTheNewPasswordIsAValidationErrorNotACrash() throws Exception {
        // The confirmation check ran before the binding result was consulted, so an absent newPassword was
        // dereferenced and became a 500 rather than the field error the form is built to show.
        mvc.perform(post("/app/profile/change-password").with(user("customer").roles("USER")).with(csrf())
                        .param("currentPassword", "Current123!")
                        .param("confirmPassword", "NewPassword1!"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Change password")));

        verify(authenticatedClient, never()).changePassword(any());
    }

    @Test
    void aRejectedCurrentPasswordIsShownOnItsOwnFieldRatherThanAsABanner() throws Exception {
        when(authenticatedClient.changePassword(any())).thenThrow(new com.orderprocessing.webui.exception
                .BackendClientException(org.springframework.http.HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
                "Current password is incorrect",
                java.util.Map.of("currentPassword", "Current password is incorrect")));

        mvc.perform(post("/app/profile/change-password").with(user("customer").roles("USER")).with(csrf())
                        .param("currentPassword", "Wrong123!")
                        .param("newPassword", "NewPassword1!")
                        .param("confirmPassword", "NewPassword1!"))
                .andExpect(status().isOk())
                // Not merely present on the page: the summary banner lists global errors only, so asserting the
                // text is somewhere in the HTML would pass just as well with a form-level rejection.
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "<div class=\"field-error\">Current password is incorrect</div>")));
    }

    @Test
    void cartAndCheckoutWorkAsNormalFormsWithoutHtmx() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        mvc.perform(post("/app/cart/items").with(user("customer").roles("USER")).with(csrf()).session(session)
                        .param("productId", PRODUCT_ID.toString()).param("quantity", "2"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/app/cart"));
        mvc.perform(get("/app/cart").with(user("customer").roles("USER")).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Order estimate")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Your cart is empty"))));
        mvc.perform(get("/app/checkout").with(user("customer").roles("USER")).session(session))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Confirm your order")));
    }

    @Test
    void invalidHtmxCartQuantityReturnsAnInlineFragmentError() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        var customer = user("customer").roles("USER");
        mvc.perform(post("/app/cart/items").with(customer).with(csrf()).session(session)
                        .param("productId", PRODUCT_ID.toString()).param("quantity", "2"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/app/cart/items/{id}/quantity", PRODUCT_ID)
                        .header("HX-Request", "true")
                        .with(customer).with(csrf()).session(session)
                        .param("quantity", "0"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Enter a valid quantity")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Order estimate")));
    }

    @Test
    void checkoutUsesTheReducedInStockQuantityForBothValidationAndOrderCreation() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        QuoteItemView outOfStock = new QuoteItemView(PRODUCT_ID, "Signal Lamp", new BigDecimal("29.90"),
                true, 8, 3, false);
        QuoteItemView reduced = new QuoteItemView(PRODUCT_ID, "Signal Lamp", new BigDecimal("29.90"),
                true, 2, 3, true);
        CartView staleQuote = new CartView(List.of(outOfStock), new BigDecimal("239.20"), false);
        CartView validQuote = new CartView(List.of(reduced), new BigDecimal("59.80"), true);
        Instant now = Instant.parse("2026-01-02T03:04:05Z");
        OrderView created = new OrderView(ORDER_ID, USER_ID, "PENDING", new BigDecimal("59.80"), null,
                List.of(), now, now, true);
        when(authenticatedClient.quote(anyMap())).thenReturn(staleQuote, validQuote, validQuote);
        when(authenticatedClient.createOrder(anyMap(), any(), anyString())).thenReturn(created);
        var customer = user("customer").roles("USER");

        mvc.perform(post("/app/cart/items").with(customer).with(csrf()).session(session)
                        .param("productId", PRODUCT_ID.toString()).param("quantity", "8"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/app/checkout").with(customer).session(session))
                .andExpect(status().isOk());
        mvc.perform(post("/app/cart/items/{id}/quantity", PRODUCT_ID).with(customer).with(csrf()).session(session)
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/app/checkout").with(customer).session(session))
                .andExpect(status().isOk());

        String key = (String) session.getAttribute(CheckoutController.class.getName() + ".IDEMPOTENCY_KEY");
        mvc.perform(post("/app/checkout").with(customer).with(csrf()).session(session)
                        .param("idempotencyKey", key)
                        .param("addressId", "dddddddd-1111-1111-1111-111111111111"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/orders/" + ORDER_ID));

        verify(authenticatedClient).createOrder(Map.of(PRODUCT_ID, 2),
                UUID.fromString("dddddddd-1111-1111-1111-111111111111"), key);
    }

    @Test
    void checkoutRequiresAnotherReviewWhenTheCartChangesAfterConfirmation() throws Exception {
        var session = new org.springframework.mock.web.MockHttpSession();
        var customer = user("customer").roles("USER");
        mvc.perform(post("/app/cart/items").with(customer).with(csrf()).session(session)
                        .param("productId", PRODUCT_ID.toString()).param("quantity", "2"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/app/checkout").with(customer).session(session))
                .andExpect(status().isOk());
        String key = (String) session.getAttribute(CheckoutController.class.getName() + ".IDEMPOTENCY_KEY");

        mvc.perform(post("/app/cart/items/{id}/quantity", PRODUCT_ID).with(customer).with(csrf()).session(session)
                        .param("quantity", "3"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/app/checkout").with(customer).with(csrf()).session(session)
                        .param("idempotencyKey", key))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/checkout"))
                .andExpect(flash().attribute("warning",
                        "Your cart changed after review. Confirm the refreshed total before ordering."));

        verify(authenticatedClient, never()).createOrder(anyMap(), any(), anyString());
    }

    @Test
    void administratorTemplatesRenderWithSanitizedData() throws Exception {
        var admin = user("admin").roles("ADMIN");
        mvc.perform(get("/admin/products").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/products/new").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/products/{id}/edit", PRODUCT_ID).with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/inventory").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/orders").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/orders/{id}", ORDER_ID).with(admin)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "hx-get=\"/admin/orders/" + ORDER_ID + "/status\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "action=\"/admin/orders/" + ORDER_ID + "/cancel\"")));
        mvc.perform(get("/admin/orders/{id}/status", ORDER_ID).with(admin)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Administrative order detail"))));
        mvc.perform(post("/admin/orders/{id}/cancel", ORDER_ID).with(admin).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders/" + ORDER_ID));
        verify(authenticatedClient).cancelOrder(ORDER_ID);
        mvc.perform(get("/admin/users").with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/users/{id}", USER_ID).with(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/system").with(admin)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("never environment values")));
    }
}
