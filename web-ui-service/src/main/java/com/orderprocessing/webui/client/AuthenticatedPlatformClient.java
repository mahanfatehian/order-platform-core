package com.orderprocessing.webui.client;

import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.dto.*;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.exception.SessionExpiredException;
import com.orderprocessing.webui.form.*;
import com.orderprocessing.webui.model.UiSessionTokens;
import com.orderprocessing.webui.service.SessionTokenService;
import com.orderprocessing.webui.service.UiAuthenticationService;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Component
public class AuthenticatedPlatformClient {
    private final PlatformClient client;
    private final SessionTokenService tokens;
    private final UiAuthenticationService authentication;
    private final WebUiProperties properties;

    public AuthenticatedPlatformClient(PlatformClient client, SessionTokenService tokens,
                                       UiAuthenticationService authentication, WebUiProperties properties) {
        this.client = client;
        this.tokens = tokens;
        this.authentication = authentication;
        this.properties = properties;
    }

    public PageResponse<ProductView> products(int page, int size, String q, String sort, boolean inStock) {
        return get(token -> client.products(token, page, size, q, sort, inStock));
    }
    public ProductView product(UUID id) { return get(token -> client.product(token, id)); }
    public CartView quote(Map<UUID, Integer> quantities) { return get(token -> client.quote(token, quantities)); }
    public OrderView createOrder(Map<UUID, Integer> quantities, UUID addressId, String key) {
        return createOrder(quantities, addressId, key, null);
    }
    public OrderView createOrder(Map<UUID, Integer> quantities, UUID addressId, String key, Integer returnDays) {
        return createOrder(quantities, addressId, key, returnDays, null);
    }
    public OrderView createOrder(Map<UUID, Integer> quantities, UUID addressId, String key, Integer returnDays,
                                 String courierNote) {
        return mutate(token -> client.createOrder(token, quantities, addressId, key, returnDays, courierNote));
    }
    public CheckoutSheetView saveCheckoutSheet(java.util.Map<String, Object> body) {
        return mutate(token -> client.saveCheckoutSheet(token, body));
    }
    public List<AddressView> addresses() { return get(client::addresses); }
    public AddressView address(UUID id) { return get(token -> client.address(token, id)); }
    public AddressView createAddress(AddressForm form) { return mutate(token -> client.createAddress(token, form)); }
    public AddressView updateAddress(UUID id, AddressForm form) { return mutate(token -> client.updateAddress(token, id, form)); }
    public Void deleteAddress(UUID id) { return mutate(token -> { client.deleteAddress(token, id); return null; }); }
    public PageResponse<OrderView> myOrders(int page, int size) { return get(token -> client.myOrders(token, page, size)); }
    public OrderView order(UUID id) { return get(token -> client.order(token, id)); }
    public OrderView cancelOrder(UUID id) { return mutate(token -> client.cancelOrder(token, id)); }
    public UserView profile() { return get(client::profile); }
    public UserView updateProfile(ProfileForm form) { return mutate(token -> client.updateProfile(token, form)); }
    public Void changePassword(ChangePasswordForm form) { return mutate(token -> { client.changePassword(token, form); return null; }); }
    public PageResponse<UserView> adminUsers(int page, int size, String search) { return get(t -> client.adminUsers(t, page, size, search)); }
    public TopupStartView startTopup(long amountRials, String idempotencyKey) {
        return mutate(token -> client.startTopup(token, amountRials, idempotencyKey));
    }

    public TopupChargeView completeTopup(UUID intentId, String authority, String rawStatus, long reportedAmountRials) {
        return mutate(token -> client.completeTopup(token, intentId, authority, rawStatus, reportedAmountRials));
    }

    public WalletEntryView creditWallet(UUID userId, long amount, String reason, String idempotencyKey) {
        return mutate(t -> client.creditWallet(t, userId, amount, reason, idempotencyKey));
    }
    public List<WalletEntryView> walletEntries(UUID userId) { return get(t -> client.walletEntries(t, userId)); }
    public WalletBalanceView walletBalance(UUID userId) { return get(t -> client.walletBalance(t, userId)); }
    public WalletBalanceView myWalletBalance() { return get(client::myWalletBalance); }
    public List<WalletEntryView> myWalletEntries() { return get(client::myWalletEntries); }
    public List<OpenHoldView> myOpenHolds() { return get(client::myOpenHolds); }
    public List<ClosureView> closures() { return get(client::closures); }
    public List<PriceChangeView> priceJournal() { return get(client::priceJournal); }
    public List<ShopQuestionView> myQuestions() { return get(client::myQuestions); }
    public ShopQuestionView askQuestion(String subject, String body, String clientToken, UUID orderId) {
        return mutate(token -> client.askQuestion(token, subject, body, clientToken, orderId));
    }
    public List<ShopQuestionView> adminQuestions() { return get(client::adminQuestions); }
    public ShopQuestionView replyQuestion(UUID id, String reply) {
        return mutate(token -> client.replyQuestion(token, id, reply));
    }
    public List<CheckoutSheetView> adminCheckoutSheets() { return get(client::adminCheckoutSheets); }
    public List<SavedProductView> savedProducts() { return get(client::savedProducts); }
    public SavedProductView saveProduct(UUID productId) {
        return mutate(token -> client.saveProduct(token, productId));
    }
    public void removeSavedProduct(UUID productId) {
        mutate(token -> { client.removeSavedProduct(token, productId); return null; });
    }
    public List<RestockWatchView> restockWatches() { return get(client::restockWatches); }
    public RestockWatchView watchRestock(UUID productId) {
        return mutate(token -> client.watchRestock(token, productId));
    }
    public void removeRestockWatch(UUID productId) {
        mutate(token -> { client.removeRestockWatch(token, productId); return null; });
    }
    public List<RestockWatchView> adminRestockWatches() { return get(client::adminRestockWatches); }
    public List<ShelfPlaceView> shelfPlaces() { return get(client::shelfPlaces); }
    public ShelfPlaceView setShelfPlace(UUID productId, String code) {
        return mutate(token -> client.setShelfPlace(token, productId, code));
    }
    public CareLineView careLine(UUID productId) { return get(token -> client.careLine(token, productId)); }
    public CareLineView publicCare(UUID productId) { return client.publicCare(productId); }
    public ProductWeightView publicWeight(UUID productId) { return client.publicWeight(productId); }
    public CareLineView setCareLine(UUID productId, String line) {
        return mutate(token -> client.setCareLine(token, productId, line));
    }
    public List<PackNoteView> packNotes() { return get(client::packNotes); }
    public PackNoteView storePackNote(UUID orderId, String note) {
        return mutate(token -> client.storePackNote(token, orderId, note));
    }
    public List<DeliveryAttemptView> deliveryAttempts() { return get(client::deliveryAttempts); }
    public DeliveryAttemptView recordDeliveryAttempt(UUID orderId, String reason) {
        return mutate(token -> client.recordDeliveryAttempt(token, orderId, reason));
    }
    public java.util.List<ParcelCountView> parcelCounts() { return get(client::parcelCounts); }
    public ParcelCountView storeParcelCount(java.util.UUID orderId, Integer pieces) {
        return mutate(token -> client.storeParcelCount(token, orderId, pieces));
    }


    public java.util.List<ProductWeightView> productWeights() { return get(client::productWeights); }
    public ProductWeightView setProductWeight(java.util.UUID productId, String grams) {
        return mutate(token -> client.setProductWeight(token, productId, grams));
    }


    public java.util.List<DamageReportView> damageReports() { return get(client::damageReports); }


    public java.util.List<DamageReportView> myDamageReports() { return get(client::myDamageReports); }
    public DamageReportView reportDamage(java.util.UUID orderId, String reason) {
        return mutate(token -> client.reportDamage(token, orderId, reason));
    }


    public java.util.List<ShiftNoteView> shiftNotes() { return get(client::shiftNotes); }
    public ShiftNoteView storeShiftNote(java.time.LocalDate date, String note) {
        return mutate(token -> client.storeShiftNote(token, date, note));
    }


    public java.util.List<ReorderPointView> reorderPoints() { return get(client::reorderPoints); }
    public ReorderPointView setReorderPoint(java.util.UUID productId, String units) {
        return mutate(token -> client.setReorderPoint(token, productId, units));
    }



    public java.util.List<BoxSizeView> boxSizes() { return get(client::boxSizes); }
    public BoxSizeView storeBoxSize(java.util.UUID orderId, String boxSize) {
        return mutate(token -> client.storeBoxSize(token, orderId, boxSize));
    }



    public java.util.List<WarrantyDaysView> warranties() { return get(client::warranties); }
    public WarrantyDaysView setWarrantyDays(java.util.UUID productId, String days) {
        return mutate(token -> client.setWarrantyDays(token, productId, days));
    }



    public java.util.List<GiftNoteView> myGiftNotes() { return get(client::myGiftNotes); }
    public GiftNoteView storeGiftNote(java.util.UUID orderId, String note) {
        return mutate(token -> client.storeGiftNote(token, orderId, note));
    }
    public java.util.List<GiftNoteView> giftNotes() { return get(client::giftNotes); }



    public java.util.List<PickupCodeView> pickupCodes() { return get(client::pickupCodes); }
    public PickupCodeView storePickupCode(java.util.UUID orderId, String code) {
        return mutate(token -> client.storePickupCode(token, orderId, code));
    }
    public java.util.List<PickupCodeView> myPickupCodes() { return get(client::myPickupCodes); }



    public java.util.List<ShelfLabelView> shelfLabels() { return get(client::shelfLabels); }
    public ShelfLabelView setShelfLabel(java.util.UUID productId, String label) {
        return mutate(token -> client.setShelfLabel(token, productId, label));
    }



    public QuietHourView quietHour() { return get(client::quietHour); }
    public QuietHourView setQuietHour(String hour) {
        return mutate(token -> client.setQuietHour(token, hour));
    }


    public java.util.List<PreparationDaysView> preparationDays() { return get(client::preparationDays); }
    public PreparationDaysView setPreparationDays(java.util.UUID productId, String days) {
        return mutate(token -> client.setPreparationDays(token, productId, days));
    }

    public java.util.List<DoorCodeView> myDoorCodes() { return get(client::myDoorCodes); }
    public DoorCodeView storeDoorCode(java.util.UUID orderId, String code) {
        return mutate(token -> client.storeDoorCode(token, orderId, code));
    }
    public java.util.List<DoorCodeView> doorCodes() { return get(client::doorCodes); }

    public OpenHourView openHour() { return get(client::openHour); }
    public OpenHourView setOpenHour(String hour) {
        return mutate(token -> client.setOpenHour(token, hour));
    }

    public java.util.List<AskForNameView> askForNames() { return get(client::askForNames); }
    public AskForNameView storeAskForName(java.util.UUID orderId, String name) {
        return mutate(token -> client.storeAskForName(token, orderId, name));
    }


    public ClosureView addClosure(java.time.LocalDate date, String reason) {
        return mutate(t -> client.addClosure(t, date, reason));
    }
    public void removeClosure(java.time.LocalDate date) {
        mutate(t -> { client.removeClosure(t, date); return null; });
    }
    public TaxRateView taxRate() { return get(client::taxRate); }
    public List<TaxRateChangeView> taxRateHistory() { return get(client::taxRateHistory); }
    public InvoiceCopyPageView invoiceCopies() { return get(client::invoiceCopies); }
    public InvoiceCopyPageView myInvoiceCopies() { return get(client::myInvoiceCopies); }
    public CarrierRejectionPageView carrierRejections() { return get(client::carrierRejections); }
    public StatusHistoryPageView statusHistory() { return get(client::statusHistory); }
    public ReconciliationReportView reconciliation() { return get(client::reconciliation); }
    public int runReconciliation() { return mutate(client::runReconciliation); }
    public TaxRateView setTaxRate(int rateBps) { return mutate(t -> client.setTaxRate(t, rateBps)); }
    public PageResponse<StockReceiptView> stockReceipts(int page, int size) {
        return get(t -> client.stockReceipts(t, page, size));
    }
    public UserView adminUser(UUID id) { return get(t -> client.adminUser(t, id)); }
    public UserView setUserStatus(UUID id, boolean enabled) { return mutate(t -> client.setUserStatus(t, id, enabled)); }
    public UserView setUserRoles(UUID id, Set<String> roles) { return mutate(t -> client.setUserRoles(t, id, roles)); }
    public PageResponse<ProductView> adminProducts(int page, int size, String search) { return get(t -> client.adminProducts(t, page, size, search)); }
    public ProductView adminProduct(UUID id) { return get(t -> client.adminProduct(t, id)); }
    public java.util.List<CategoryView> categories() { return get(client::categories); }
    public CategoryView createCategory(String name) { return mutate(t -> client.createCategory(t, name)); }
    public PictureView uploadPicture(UUID productId, String contentType, byte[] bytes) {
        return mutate(t -> client.uploadPicture(t, productId, contentType, bytes));
    }
    public PictureBytes productPicture(UUID productId, UUID pictureId) { return get(t -> client.productPicture(t, productId, pictureId)); }
    public StockReceiptView receiveStock(UUID productId, int quantity, String reason, String idempotencyKey) {
        return mutate(t -> client.receiveStock(t, productId, quantity, reason, idempotencyKey));
    }
    public ProductView createProduct(ProductForm form) { return mutate(t -> client.createProduct(t, form)); }
    public ProductView updateProduct(UUID id, ProductForm form) { return mutate(t -> client.updateProduct(t, id, form)); }
    public ProductView setProductActive(UUID id, boolean active) { return mutate(t -> client.setProductActive(t, id, active)); }
    public PageResponse<InventoryView> inventory(int page, int size, String search) { return get(t -> client.inventory(t, page, size, search)); }
    public InventoryView updateInventory(UUID id, int quantity) { return mutate(t -> client.updateInventory(t, id, quantity)); }
    public PageResponse<OrderView> adminOrders(int page, int size, String status, String search) {
        return get(t -> client.adminOrders(t, page, size, status, search));
    }
    public PageResponse<OrderView> fulfillmentOrders(int page, int size, String status) {
        return get(t -> client.fulfillmentOrders(t, page, size, status));
    }
    public OrderView fulfillmentOrder(UUID id) { return get(t -> client.fulfillmentOrder(t, id)); }
    public void requestReturn(UUID id) { mutate(t -> { client.requestReturn(t, id); return null; }); }
    public void acceptReturn(UUID id) { mutate(t -> { client.acceptReturn(t, id); return null; }); }
    public void rejectReturn(UUID id) { mutate(t -> { client.rejectReturn(t, id); return null; }); }
    public List<ReturnQueueView> requestedReturns() { return get(client::requestedReturns); }
    public ReturnView orderReturn(UUID id) { return get(t -> client.orderReturn(t, id)); }
    public OrderView packOrder(UUID id) { return mutate(t -> client.packOrder(t, id)); }
    public OrderView shipOrder(UUID id, String trackingReference) {
        return mutate(t -> client.shipOrder(t, id, trackingReference));
    }
    public OrderView deliverOrder(UUID id) { return mutate(t -> client.deliverOrder(t, id)); }
    public List<OrderHistoryView> orderHistory(UUID id) { return get(t -> client.orderHistory(t, id)); }
    public List<ServiceStatusView> serviceHealth() { return client.serviceHealth(); }

    private <T> T get(Function<String, T> operation) {
        UiSessionTokens tokenPair = validTokens();
        try {
            return operation.apply(tokenPair.accessToken());
        } catch (BackendClientException exception) {
            if (exception.getStatus().value() != 401) throw exception;
            UiSessionTokens refreshed = forceRefresh();
            try {
                return operation.apply(refreshed.accessToken());
            } catch (BackendClientException retryFailure) {
                if (retryFailure.getStatus().value() == 401) {
                    authentication.expireCurrentSession();
                    throw new SessionExpiredException("Your session expired. Please sign in again.", retryFailure);
                }
                throw retryFailure;
            }
        }
    }

    private <T> T mutate(Function<String, T> operation) {
        try {
            return operation.apply(validTokens().accessToken());
        } catch (BackendClientException exception) {
            if (exception.getStatus().value() == 401) {
                authentication.expireCurrentSession();
                throw new SessionExpiredException("Your session expired. Please sign in again.", exception);
            }
            throw exception;
        }
    }

    private UiSessionTokens validTokens() {
        UiSessionTokens current = tokens.current().orElseThrow(() -> new SessionExpiredException("Your session expired", null));
        Instant threshold = Instant.now().plus(properties.getSecurity().getRefreshSkew());
        return current.accessExpiresWithin(threshold) ? authentication.refreshCurrentSession() : current;
    }

    private UiSessionTokens forceRefresh() {
        UiSessionTokens current = tokens.current().orElseThrow(() -> new SessionExpiredException("Your session expired", null));
        // force the normal refresh path by replacing only the in-session access expiry
        tokens.saveCurrent(new UiSessionTokens(current.accessToken(), current.refreshToken(), Instant.EPOCH, current.refreshExpiresAt()));
        return authentication.refreshCurrentSession();
    }
}
