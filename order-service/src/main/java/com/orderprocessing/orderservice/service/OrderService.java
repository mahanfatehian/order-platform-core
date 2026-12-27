package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.sheet.CourierNote;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderprocessing.kafkacommon.KafkaEventRegistry;
import com.orderprocessing.kafkacommon.config.KafkaTopicNames;
import com.orderprocessing.kafkacommon.event.DomainEvent;
import com.orderprocessing.kafkacommon.event.OrderCancelledEvent;
import com.orderprocessing.kafkacommon.event.OrderConfirmedEvent;
import com.orderprocessing.kafkacommon.event.OrderDeliveredEvent;
import com.orderprocessing.kafkacommon.event.OrderFulfillmentEvent;
import com.orderprocessing.kafkacommon.event.OrderFailedEvent;
import com.orderprocessing.kafkacommon.event.OrderPackagedEvent;
import com.orderprocessing.kafkacommon.event.OrderPlacedEvent;
import com.orderprocessing.kafkacommon.event.OrderShippedEvent;
import com.orderprocessing.kafkacommon.event.RefundPostedEvent;
import com.orderprocessing.kafkacommon.event.StockInsufficientEvent;
import com.orderprocessing.kafkacommon.event.StockReservedEvent;
import com.orderprocessing.orderservice.client.AddressBookClient;
import com.orderprocessing.orderservice.client.StoreServiceClient;
import com.orderprocessing.orderservice.client.WalletLedgerClient;
import com.orderprocessing.orderservice.dto.CreateOrderRequest;
import com.orderprocessing.orderservice.dto.OrderItemRequest;
import com.orderprocessing.orderservice.dto.OrderItemResponse;
import com.orderprocessing.orderservice.dto.OrderResponse;
import com.orderprocessing.orderservice.returns.ReturnSnapshot;
import com.orderprocessing.orderservice.dto.OrderStatusHistoryResponse;
import com.orderprocessing.orderservice.dto.PageResponse;
import com.orderprocessing.orderservice.dto.ReconciliationRow;
import com.orderprocessing.orderservice.dto.StoreQuoteItemRequest;
import com.orderprocessing.orderservice.dto.StoreQuoteItemResponse;
import com.orderprocessing.orderservice.dto.StoreQuoteRequest;
import com.orderprocessing.orderservice.dto.StoreQuoteResponse;
import com.orderprocessing.orderservice.carrier.CarrierHandoffService;
import com.orderprocessing.orderservice.carrier.CarrierPort;
import com.orderprocessing.orderservice.tax.TaxInvoiceIssuer;
import com.orderprocessing.orderservice.tax.TaxRateService;
import com.orderprocessing.orderservice.tax.TaxTable;
import com.orderprocessing.orderservice.exception.BlankTrackingReferenceException;
import com.orderprocessing.orderservice.exception.CarrierRejectedException;
import com.orderprocessing.orderservice.exception.ForbiddenOperationException;
import com.orderprocessing.orderservice.exception.MissingShipAddressException;
import com.orderprocessing.orderservice.exception.InvalidOrderStateException;
import com.orderprocessing.orderservice.exception.IdempotencyConflictException;
import com.orderprocessing.orderservice.exception.OrderTransitionConflictException;
import com.orderprocessing.orderservice.exception.ProductUnavailableException;
import com.orderprocessing.orderservice.exception.ResourceNotFoundException;
import com.orderprocessing.orderservice.exception.ServiceUnavailableException;
import com.orderprocessing.orderservice.money.WalletMoney;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.OrderItem;
import com.orderprocessing.orderservice.model.OrderStatusHistory;
import com.orderprocessing.orderservice.model.OutboxEvent;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.OrderStatusHistoryRepository;
import com.orderprocessing.orderservice.repository.OutboxEventRepository;
import com.orderprocessing.orderservice.repository.ProcessedKafkaEventRepository;
import feign.FeignException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ProcessedKafkaEventRepository processedEventRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final StoreServiceClient storeServiceClient;
    private final WalletLedgerClient walletLedgerClient;
    private final AddressBookClient addressBookClient;
    private final ObjectMapper objectMapper;
    private final TransactionOperations orderTransactions;
    private final KafkaTopicNames kafkaTopicNames;
    private final TaxRateService taxRates;
    private final CarrierPort carrierPort;
    private TaxInvoiceIssuer invoices;
    private CarrierHandoffService handoffs;

    public OrderService(OrderRepository orderRepository,
                        OutboxEventRepository outboxEventRepository,
                        ProcessedKafkaEventRepository processedEventRepository,
                        OrderStatusHistoryRepository historyRepository,
                        StoreServiceClient storeServiceClient,
                        WalletLedgerClient walletLedgerClient,
                        AddressBookClient addressBookClient,
                        ObjectMapper objectMapper,
                        TransactionOperations orderTransactions,
                        KafkaTopicNames kafkaTopicNames) {
        this(orderRepository, outboxEventRepository, processedEventRepository, historyRepository,
                storeServiceClient, walletLedgerClient, addressBookClient, objectMapper,
                orderTransactions, kafkaTopicNames, null, null);
    }

    public OrderService(OrderRepository orderRepository,
                        OutboxEventRepository outboxEventRepository,
                        ProcessedKafkaEventRepository processedEventRepository,
                        OrderStatusHistoryRepository historyRepository,
                        StoreServiceClient storeServiceClient,
                        WalletLedgerClient walletLedgerClient,
                        AddressBookClient addressBookClient,
                        ObjectMapper objectMapper,
                        TransactionOperations orderTransactions,
                        KafkaTopicNames kafkaTopicNames,
                        TaxRateService taxRates) {
        this(orderRepository, outboxEventRepository, processedEventRepository, historyRepository,
                storeServiceClient, walletLedgerClient, addressBookClient, objectMapper,
                orderTransactions, kafkaTopicNames, taxRates, null);
    }

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        OutboxEventRepository outboxEventRepository,
                        ProcessedKafkaEventRepository processedEventRepository,
                        OrderStatusHistoryRepository historyRepository,
                        StoreServiceClient storeServiceClient,
                        WalletLedgerClient walletLedgerClient,
                        AddressBookClient addressBookClient,
                        ObjectMapper objectMapper,
                        TransactionOperations orderTransactions,
                        KafkaTopicNames kafkaTopicNames,
                        TaxRateService taxRates,
                        @Autowired(required = false) CarrierPort carrierPort) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.processedEventRepository = processedEventRepository;
        this.historyRepository = historyRepository;
        this.storeServiceClient = storeServiceClient;
        this.walletLedgerClient = walletLedgerClient;
        this.addressBookClient = addressBookClient;
        this.objectMapper = objectMapper;
        this.orderTransactions = orderTransactions;
        this.kafkaTopicNames = kafkaTopicNames;
        this.taxRates = taxRates;
        this.carrierPort = carrierPort;
    }

    @Autowired(required = false)
    public void setTaxInvoiceIssuer(TaxInvoiceIssuer invoices) {
        this.invoices = invoices;
    }

    @Autowired(required = false)
    public void setCarrierHandoffs(CarrierHandoffService handoffs) {
        this.handoffs = handoffs;
    }

    public OrderResponse createOrder(UUID userId, CreateOrderRequest request,
                                     String idempotencyKey, String correlationId) {
        String normalizedCorrelationId = normalizeCorrelationId(correlationId);
        String normalizedKey = normalizeIdempotencyKey(idempotencyKey);
        Map<UUID, Integer> quantities = normalizeItems(request.getItems());
        Optional<Order> existing = findIdempotentOrder(userId, normalizedKey);
        if (existing.isPresent()) {
            return replayOrConflict(existing.get(), quantities, ReturnSnapshot.clean(request.getReturnDays()));
        }
        AddressBookClient.ShipToAddress shipTo = requireShipTo(userId, request.getAddressId());
        String courierNote = CourierNote.clean(request.getCourierNote());

        StoreQuoteResponse quote = loadAuthoritativeQuote(quantities);
        Map<UUID, StoreQuoteItemResponse> quoteByProduct = validateQuote(quantities, quote);
        BigDecimal total = quotedTotal(quantities, quoteByProduct);
        TaxTable tax = taxRates == null ? TaxTable.none() : taxRates.current();
        long goodsMinor = WalletMoney.minorUnits(total);
        long taxMinor = tax.taxMinor(goodsMinor);
        long minor = goodsMinor + taxMinor;
        UUID orderId = plannedOrderId(userId, normalizedKey);
        String holdKey = normalizedKey == null ? orderId.toString() : normalizedKey;
        WalletLedgerClient.HoldPlaced hold = walletLedgerClient.placeHold(
                userId, orderId, minor, holdKey, normalizedCorrelationId);
        return Objects.requireNonNull(orderTransactions.execute(status ->
                persistQuotedOrder(userId, quantities, quoteByProduct, normalizedKey, normalizedCorrelationId,
                        orderId, hold, shipTo, tax.rateBps(), taxMinor,
                        ReturnSnapshot.clean(request.getReturnDays()), courierNote)));
    }

    private AddressBookClient.ShipToAddress requireShipTo(UUID userId, UUID addressId) {
        if (addressId == null) {
            throw new IllegalArgumentException("A ship-to address is required");
        }
        AddressBookClient.ShipToAddress address = addressBookClient.findOwned(userId, addressId);
        if (address == null || !"IR".equals(address.country())
                || blank(address.recipient()) || blank(address.line1()) || blank(address.city())
                || blank(address.region()) || blank(address.postalCode()) || blank(address.phone())) {
            throw new IllegalArgumentException("Only a complete IR address can be used");
        }
        return address;
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private OrderResponse persistQuotedOrder(UUID userId,
                                             Map<UUID, Integer> quantities,
                                             Map<UUID, StoreQuoteItemResponse> quoteByProduct,
                                             String normalizedKey,
                                             String normalizedCorrelationId,
                                              UUID orderId,
                                              WalletLedgerClient.HoldPlaced hold,
                                              AddressBookClient.ShipToAddress shipTo,
                                              int taxRateBps,
                                              long taxMinor,
                                              int returnDays,
                                              String courierNote) {
        if (normalizedKey != null) {
            orderRepository.acquireIdempotencyLock(userId + ":" + normalizedKey);
            Optional<Order> existing = findIdempotentOrder(userId, normalizedKey);
            if (existing.isPresent()) {
                return replayOrConflict(existing.get(), quantities, returnDays);
            }
        }

        Instant now = Instant.now();
        Order order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setStatus(Order.Status.PENDING);
        order.setFailureReason(null);
        order.setIdempotencyKey(normalizedKey);
        order.setWalletHoldId(hold.holdId());
        order.setWalletAmountMinor(hold.amountMinor());
        copyShipTo(order, shipTo);
        order.setReturnDaysSnapshot(returnDays);
        order.setCourierNote(courierNote == null ? "" : courierNote);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<UUID, Integer> requested : quantities.entrySet()) {
            StoreQuoteItemResponse product = quoteByProduct.get(requested.getKey());
            OrderItem item = new OrderItem();
            item.setId(UUID.randomUUID());
            item.setOrder(order);
            item.setProductId(product.productId());
            item.setProductName(product.name());
            item.setUnitPrice(product.unitPrice());
            item.setQuantity(requested.getValue());
            item.setCreatedAt(now);
            item.setUpdatedAt(now);
            items.add(item);
            total = total.add(product.unitPrice().multiply(BigDecimal.valueOf(requested.getValue())));
        }
        order.setItems(items);
        order.setTotalAmount(total);
        order.setTaxRateBps(taxRateBps);
        order.setTaxAmountMinor(taxMinor);
        orderRepository.save(order);

        OrderPlacedEvent placed = new OrderPlacedEvent();
        placed.setOrderId(order.getId());
        placed.setUserId(userId);
        placed.setItems(quantities);
        placed.setCorrelationId(normalizedCorrelationId);
        recordHistory(order, placed, null, Order.Status.PENDING, userId, "ROLE_CUSTOMER",
                "Order submitted by customer");
        addOutbox(order.getId(), kafkaTopicNames.orderEvents(), placed);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrders(UUID userId, Order.Status status, Pageable pageable) {
        Specification<Order> specification = (root, query, cb) -> cb.equal(root.get("userId"), userId);
        if (status != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return PageResponse.from(orders, this::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAdminOrders(Order.Status status, UUID userId, UUID orderId, String search,
                                                       Pageable pageable) {
        Specification<Order> specification = Specification.where(null);
        if (status != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (userId != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("userId"), userId));
        }
        if (orderId != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("id"), orderId));
        }
        if (search != null && !search.isBlank()) {
            UUID searchId;
            try {
                searchId = UUID.fromString(search.trim());
            } catch (IllegalArgumentException ex) {
                searchId = null;
            }
            if (searchId == null) {
                specification = specification.and((root, query, cb) -> cb.disjunction());
            } else {
                UUID matchedId = searchId;
                specification = specification.and((root, query, cb) -> cb.or(
                        cb.equal(root.get("id"), matchedId), cb.equal(root.get("userId"), matchedId)));
            }
        }
        Page<Order> orders = orderRepository.findAll(specification, pageable);
        return PageResponse.from(orders, this::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getFulfillmentOrders(Order.Status status,
                                                             Set<String> actorRoles,
                                                             Pageable pageable) {
        Set<Order.Status> allowedStatuses = FulfillmentAccess.queue(actorRoles);
        if (allowedStatuses.isEmpty()) {
            throw new ForbiddenOperationException("A fulfillment role is required to view this queue");
        }
        if (status != null && !allowedStatuses.contains(status)) {
            throw new ForbiddenOperationException("Your role cannot view the " + status + " fulfillment queue");
        }

        Specification<Order> specification = status == null
                ? (root, query, cb) -> root.get("status").in(allowedStatuses)
                : (root, query, cb) -> cb.equal(root.get("status"), status);
        return PageResponse.from(orderRepository.findAll(specification, pageable), this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getFulfillmentOrder(UUID id, Set<String> actorRoles) {
        Set<Order.Status> allowedStatuses = FulfillmentAccess.slip(actorRoles);
        if (allowedStatuses.isEmpty()) {
            throw new ForbiddenOperationException("A fulfillment role is required to view this order");
        }
        Order order = findWithItems(id);
        if (!allowedStatuses.contains(order.getStatus())) {
            throw new ForbiddenOperationException("This order is not on your queue");
        }
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id, UUID actorUserId, boolean admin) {
        Order order = findWithItems(id);
        assertOwner(order, actorUserId, admin);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getAdminOrder(UUID id) {
        return toResponse(findWithItems(id));
    }

    @Transactional(readOnly = true)
    public List<OrderStatusHistoryResponse> getOrderHistory(UUID id,
                                                            UUID actorUserId,
                                                            boolean canViewAnyOrder) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        assertOwner(order, actorUserId, canViewAnyOrder);
        return historyRepository.findByOrderIdOrderByRecordedAtAsc(id).stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    @Transactional
    public OrderResponse cancelOrder(UUID id, UUID actorUserId, boolean admin, String correlationId) {
        Order order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        assertOwner(order, actorUserId, admin);
        order.getItems().size();
        if (order.getStatus() == Order.Status.CANCELLED) {
            return toResponse(order);
        }
        if (order.getStatus() != Order.Status.PENDING && order.getStatus() != Order.Status.CONFIRMED) {
            throw new InvalidOrderStateException("Order cannot be cancelled in its current state");
        }
        UUID refundEntryId = null;
        if (order.getStatus() == Order.Status.PENDING) {
            releaseOpenHold(order, correlationId);
        } else {
            refundEntryId = refundConfirmedCapture(order, correlationId);
        }

        Order.Status previousStatus = order.getStatus();
        String actorRole = admin ? "ROLE_ADMIN" : "ROLE_CUSTOMER";
        String reason = admin ? "Order cancelled by administrator" : "Order cancelled by customer";
        String normalizedCorrelationId = normalizeCorrelationId(correlationId);
        order.setStatus(Order.Status.CANCELLED);
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);

        OrderCancelledEvent cancelled = new OrderCancelledEvent();
        cancelled.setOrderId(order.getId());
        cancelled.setItems(order.getItems().stream().collect(Collectors.toMap(
                OrderItem::getProductId, OrderItem::getQuantity, Math::addExact, LinkedHashMap::new)));
        cancelled.setReason(reason);
        cancelled.setActorUserId(actorUserId);
        cancelled.setActorRole(actorRole);
        cancelled.setFromStatus(previousStatus.name());
        cancelled.setToStatus(Order.Status.CANCELLED.name());
        cancelled.setSchemaVersion(2);
        cancelled.setCorrelationId(normalizedCorrelationId);
        recordHistory(order, cancelled, previousStatus, Order.Status.CANCELLED, actorUserId, actorRole, reason);
        addOutbox(order.getId(), kafkaTopicNames.orderEvents(), cancelled);
        if (refundEntryId != null) {
            RefundPostedEvent posted = new RefundPostedEvent();
            posted.setRefundEntryId(refundEntryId);
            posted.setOrderId(order.getId());
            posted.setUserId(order.getUserId());
            posted.setAmount(order.getWalletAmountMinor() == null ? 0L : order.getWalletAmountMinor());
            posted.setCorrelationId(normalizedCorrelationId);
            addOutbox(order.getId(), kafkaTopicNames.orderEvents(), posted);
        }
        return toResponse(order);
    }

    @Transactional
    public OrderResponse packOrder(UUID id, UUID actorUserId, String correlationId) {
        return applyFulfillmentCommand(id, actorUserId, "ROLE_WAREHOUSE", "pack",
                Order.Status.CONFIRMED, Order.Status.PACKAGED, correlationId, null,
                new OrderPackagedEvent(), "Order packaged by warehouse");
    }

    @Transactional
    public OrderResponse shipOrder(UUID id,
                                   UUID actorUserId,
                                   String correlationId,
                                   String trackingReference) {
        String normalizedTrackingReference = normalizeTrackingReference(trackingReference);
        if (carrierPort != null && normalizedTrackingReference != null) {
            String accepted = carrierPort.accept(id, normalizedTrackingReference);
            if (accepted == null || !accepted.equals(normalizedTrackingReference)) {
                throw new CarrierRejectedException();
            }
        }
        OrderResponse shipped = applyFulfillmentCommand(id, actorUserId, "ROLE_DELIVERY", "ship",
                Order.Status.PACKAGED, Order.Status.SHIPPED, correlationId, normalizedTrackingReference,
                new OrderShippedEvent(), normalizedTrackingReference == null
                        ? "Order handed to delivery"
                        : "Order handed to delivery with tracking reference " + normalizedTrackingReference);
        if (carrierPort != null) {
            recordHandoff(id, normalizedTrackingReference);
        }
        return shipped;
    }

    public void recordHandoff(UUID id, String trackingReference) {
        if (handoffs == null || trackingReference == null) {
            return;
        }
        handoffs.record(id, trackingReference);
    }

    @Transactional
    public OrderResponse deliverOrder(UUID id, UUID actorUserId, String correlationId) {
        return applyFulfillmentCommand(id, actorUserId, "ROLE_DELIVERY", "deliver",
                Order.Status.SHIPPED, Order.Status.DELIVERED, correlationId, null,
                new OrderDeliveredEvent(), "Order delivered to customer");
    }

    @Transactional
    public int failStalePendingOrders(Instant cutoff, int batchSize) {
        List<Order> staleOrders = orderRepository.lockStalePendingOrders(cutoff, batchSize);
        for (Order order : staleOrders) {
            order.getItems().size();
            releaseOpenHold(order, UUID.randomUUID().toString());
            Instant now = Instant.now();
            String reason = "Inventory confirmation timed out; reserved stock will be reconciled";
            order.setStatus(Order.Status.FAILED);
            order.setFailureReason(reason);
            order.setUpdatedAt(now);

            OrderFailedEvent failed = new OrderFailedEvent();
            failed.setOrderId(order.getId());
            failed.setUserId(order.getUserId());
            failed.setItems(order.getItems().stream().collect(Collectors.toMap(
                    OrderItem::getProductId, OrderItem::getQuantity, Math::addExact, LinkedHashMap::new)));
            failed.setSuccess(false);
            failed.setReason(reason);
            failed.setSchemaVersion(2);
            failed.setOccurredAt(now);
            failed.setCorrelationId(UUID.randomUUID().toString());
            recordHistory(order, failed, Order.Status.PENDING, Order.Status.FAILED, null,
                    "SYSTEM_RECONCILIATION", reason);
            addOutbox(order.getId(), kafkaTopicNames.orderEvents(), failed);
        }
        return staleOrders.size();
    }

    @Transactional
    public void processStockReserved(StockReservedEvent event, String topic, int partition, long offset) {
        if (!markProcessed(event, topic, partition, offset)) {
            return;
        }
        if (event.getOrderId() == null || !event.isSuccess()) {
            throw new IllegalArgumentException("Invalid StockReserved event");
        }
        Order order = lockOrder(event.getOrderId());
        if (order.getStatus() == Order.Status.PENDING) {
            order.getItems().size();
            if (order.getWalletHoldId() != null) {
                try {
                    UUID captureId = walletLedgerClient.captureHold(order.getWalletHoldId(),
                            order.getId() + ":capture", event.getCorrelationId());
                    order.setWalletCaptureEntryId(captureId);
                } catch (RuntimeException exception) {
                    failAfterCapture(order, event, "Wallet capture failed");
                    releaseQuietly(order.getWalletHoldId(), order.getId() + ":release", event.getCorrelationId());
                    return;
                }
            }
            Instant occurredAt = Instant.now();
            order.setStatus(Order.Status.CONFIRMED);
            order.setFailureReason(null);
            order.setUpdatedAt(occurredAt);
            recordHistory(order, event, Order.Status.PENDING, Order.Status.CONFIRMED, null,
                    "SYSTEM_INVENTORY", "Inventory reservation confirmed");
            addOutbox(order.getId(), kafkaTopicNames.orderEvents(), confirmedFact(order, event.getCorrelationId()));
            issueConfirmedInvoice(order);
        }
    }

    public void issueConfirmedInvoice(Order order) {
        if (invoices == null || order == null) {
            return;
        }
        try {
            invoices.issueIfAbsent(order);
        } catch (RuntimeException ex) {
            log.warn("Tax invoice was not issued for {}", order.getId());
        }
    }

    @Transactional
    public void processStockInsufficient(StockInsufficientEvent event, String topic, int partition, long offset) {
        if (!markProcessed(event, topic, partition, offset)) {
            return;
        }
        if (event.getOrderId() == null) {
            throw new IllegalArgumentException("Invalid StockInsufficient event");
        }
        Order order = lockOrder(event.getOrderId());
        if (order.getStatus() == Order.Status.PENDING) {
            releaseOpenHold(order, event.getCorrelationId());
            Instant occurredAt = Instant.now();
            order.setStatus(Order.Status.FAILED);
            order.setFailureReason(safeReason(event.getReason()));
            order.setUpdatedAt(occurredAt);
            recordHistory(order, event, Order.Status.PENDING, Order.Status.FAILED, null,
                    "SYSTEM_INVENTORY", order.getFailureReason());
        }
    }

    @Transactional
    public void processOrderPackaged(OrderPackagedEvent event, String topic, int partition, long offset) {
        observeFulfillmentFact(event, topic, partition, offset);
    }

    @Transactional
    public void processOrderShipped(OrderShippedEvent event, String topic, int partition, long offset) {
        observeFulfillmentFact(event, topic, partition, offset);
    }

    @Transactional
    public void processOrderDelivered(OrderDeliveredEvent event, String topic, int partition, long offset) {
        observeFulfillmentFact(event, topic, partition, offset);
    }

    private StoreQuoteResponse loadAuthoritativeQuote(Map<UUID, Integer> quantities) {
        StoreQuoteRequest request = new StoreQuoteRequest(quantities.entrySet().stream()
                .map(e -> new StoreQuoteItemRequest(e.getKey(), e.getValue())).toList());
        try {
            return storeServiceClient.quote(request);
        } catch (FeignException.NotFound ex) {
            throw new ResourceNotFoundException("One or more products were not found");
        } catch (FeignException ex) {
            // ServiceUnavailableException is a DomainException, and that handler does not log, so without this
            // a store-service outage fails every checkout while order-service records nothing about why.
            // Discarding ex as well left the actual cause, refused connection, timeout, upstream 500,
            // unrecoverable even in a debugger.
            log.warn("Store quote failed, rejecting order placement: status={} message={}",
                    ex.status(), ex.getMessage(), ex);
            throw new ServiceUnavailableException("Product pricing is temporarily unavailable", ex);
        }
    }

    private Map<UUID, StoreQuoteItemResponse> validateQuote(Map<UUID, Integer> quantities,
                                                            StoreQuoteResponse response) {
        if (response == null || response.items() == null) {
            log.warn("Store quote response had no items for {} requested products", quantities.size());
            throw new ServiceUnavailableException("Store quote response was invalid");
        }
        Map<UUID, StoreQuoteItemResponse> byProduct = response.items().stream()
                .collect(Collectors.toMap(StoreQuoteItemResponse::productId, Function.identity(),
                        (left, right) -> left));
        if (byProduct.size() != quantities.size()) {
            log.warn("Store quote covered {} of {} requested products", byProduct.size(), quantities.size());
            throw new ServiceUnavailableException("Store quote response was incomplete");
        }
        for (Map.Entry<UUID, Integer> requested : quantities.entrySet()) {
            StoreQuoteItemResponse item = byProduct.get(requested.getKey());
            if (item == null || item.unitPrice() == null || item.unitPrice().signum() < 0
                    || item.requestedQuantity() != requested.getValue()) {
                throw new ServiceUnavailableException("Store quote response was invalid");
            }
            if (!item.active()) {
                throw new ProductUnavailableException("An inactive product cannot be ordered");
            }
        }
        return byProduct;
    }

    private Map<UUID, Integer> normalizeItems(List<OrderItemRequest> items) {
        Map<UUID, Integer> quantities = new LinkedHashMap<>();
        items.stream().sorted(Comparator.comparing(OrderItemRequest::getProductId)).forEach(item -> {
            int combined = Math.addExact(quantities.getOrDefault(item.getProductId(), 0), item.getQuantity());
            if (combined > 10000) {
                throw new IllegalArgumentException("Combined product quantity cannot exceed 10000");
            }
            quantities.put(item.getProductId(), combined);
        });
        return quantities;
    }

    private Optional<Order> findIdempotentOrder(UUID userId, String normalizedKey) {
        if (normalizedKey == null) {
            return Optional.empty();
        }
        return orderRepository.findByUserIdAndIdempotencyKeyWithItems(userId, normalizedKey);
    }

    private OrderResponse replayOrConflict(Order existing, Map<UUID, Integer> quantities, int returnDays) {
        Map<UUID, Integer> storedQuantities = existing.getItems().stream().collect(Collectors.toMap(
                OrderItem::getProductId, OrderItem::getQuantity, Math::addExact, LinkedHashMap::new));
        if (!storedQuantities.equals(quantities)
                || (existing.getReturnDaysSnapshot() != null && existing.getReturnDaysSnapshot() != returnDays)) {
            throw new IdempotencyConflictException(
                    "Order was already created with a different order payload for this idempotency key");
        }
        return toResponse(existing);
    }

    private void addOutbox(UUID orderId, String topic, DomainEvent event) {
        OutboxEvent outbox = new OutboxEvent();
        outbox.setId(event.getEventId());
        outbox.setAggregateType("Order");
        outbox.setAggregateId(orderId.toString());
        outbox.setTopic(topic);
        outbox.setEventType(KafkaEventRegistry.eventType(event));
        try {
            outbox.setPayload(objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Unable to serialize order event", ex);
        }
        outbox.setCreatedAt(Instant.now());
        outbox.setPublished(false);
        outbox.setAttemptCount(0);
        outbox.setDeadLettered(false);
        outboxEventRepository.save(outbox);
    }

    private boolean markProcessed(DomainEvent event, String topic, int partition, long offset) {
        UUID eventId = event.getEventId();
        if (eventId == null) {
            eventId = UUID.nameUUIDFromBytes((topic + ':' + partition + ':' + offset)
                    .getBytes(StandardCharsets.UTF_8));
            event.setEventId(eventId);
        }
        return processedEventRepository.insertIfAbsent(eventId, event.getClass().getSimpleName(), topic,
                partition, offset) == 1;
    }

    private Order lockOrder(UUID id) {
        return orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private OrderResponse applyFulfillmentCommand(UUID orderId,
                                                  UUID actorUserId,
                                                  String actorRole,
                                                  String action,
                                                  Order.Status expectedStatus,
                                                  Order.Status nextStatus,
                                                  String correlationId,
                                                  String trackingReference,
                                                  OrderFulfillmentEvent event,
                                                  String reason) {
        Order order = lockOrder(orderId);
        order.getItems().size();

        if (order.getStatus() == nextStatus) {
            if (nextStatus == Order.Status.SHIPPED && trackingReference != null
                    && !Objects.equals(order.getTrackingReference(), trackingReference)) {
                if (order.getTrackingReference() != null) {
                    throw new IdempotencyConflictException(
                            "Order " + orderId + " was already shipped with a different tracking reference");
                }
                // An old row can already be shipped with no reference. Filling that blank is not a new ship.
                log.info("Recording a late tracking reference on already-shipped order {} by actor {}",
                        orderId, actorUserId);
                order.setTrackingReference(trackingReference);
                order.setUpdatedAt(Instant.now());
                orderRepository.save(order);
            }
            return toResponse(order);
        }
        if (order.getStatus() != expectedStatus) {
            throw new OrderTransitionConflictException(orderId, action, expectedStatus, order.getStatus());
        }
        if (nextStatus == Order.Status.SHIPPED && !order.hasCompleteShipSnapshot()) {
            throw new MissingShipAddressException();
        }
        if (nextStatus == Order.Status.SHIPPED && trackingReference == null) {
            throw new BlankTrackingReferenceException();
        }

        String normalizedCorrelationId = normalizeCorrelationId(correlationId);
        Instant occurredAt = Instant.now();
        event.setEventId(UUID.randomUUID());
        event.setOccurredAt(occurredAt);
        event.setSchemaVersion(2);
        event.setCorrelationId(normalizedCorrelationId);
        event.setOrderId(orderId);
        event.setUserId(order.getUserId());
        event.setActorUserId(actorUserId);
        event.setActorRole(actorRole);
        event.setFromStatus(expectedStatus.name());
        event.setToStatus(nextStatus.name());
        event.setReason(reason);
        if (event instanceof OrderShippedEvent shipped) {
            shipped.setTrackingReference(trackingReference);
            order.setTrackingReference(trackingReference);
        }

        order.setStatus(nextStatus);
        order.setUpdatedAt(occurredAt);
        if (nextStatus == Order.Status.DELIVERED && order.getDeliveredAt() == null) {
            order.setDeliveredAt(occurredAt);
        }
        orderRepository.save(order);
        recordHistory(order, event, expectedStatus, nextStatus, actorUserId, actorRole, reason);
        addOutbox(orderId, kafkaTopicNames.orderEvents(), event);
        return toResponse(order);
    }

    /**
     * Fulfillment messages on {@code order.events} are facts emitted by this
     * service, never commands. Keeping this observer allows old version-one
     * payloads to deserialize and be acknowledged without granting Kafka
     * producers authority to change order state.
     */
    private void observeFulfillmentFact(OrderFulfillmentEvent event,
                                        String topic,
                                        int partition,
                                        long offset) {
        if (event.getOrderId() == null) {
            throw new IllegalArgumentException("Invalid fulfillment event: orderId is required");
        }
        if (markProcessed(event, topic, partition, offset)) {
            log.debug("Observed {} fact for order {}; authoritative state was already changed by its command",
                    event.getClass().getSimpleName(), event.getOrderId());
        }
    }

    private void recordHistory(Order order,
                               DomainEvent event,
                               Order.Status fromStatus,
                               Order.Status toStatus,
                               UUID actorUserId,
                               String actorRole,
                               String reason) {
        UUID eventId = event.getEventId();
        if (eventId == null) {
            eventId = UUID.randomUUID();
            event.setEventId(eventId);
        }
        Instant occurredAt = event.getOccurredAt();
        if (occurredAt == null) {
            occurredAt = Instant.now();
            event.setOccurredAt(occurredAt);
        }
        String correlationId = historyCorrelationId(event);
        historyRepository.save(OrderStatusHistory.record(order.getId(), eventId, fromStatus, toStatus,
                actorUserId, actorRole, safeHistoryReason(reason), correlationId, occurredAt));
    }

    private Order findWithItems(UUID id) {
        return orderRepository.findOrderWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    private void assertOwner(Order order, UUID actorUserId, boolean admin) {
        if (!admin && !order.getUserId().equals(actorUserId)) {
            throw new ForbiddenOperationException("This order belongs to another user");
        }
    }

    private String normalizeIdempotencyKey(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String key = value.trim();
        if (key.length() > 100) {
            throw new IllegalArgumentException("Idempotency key cannot exceed 100 characters");
        }
        return key;
    }

    /** Width of order_status_history.correlation_id; the edge itself allows up to 128 characters. */
    private static final int MAX_CORRELATION_ID_LENGTH = 100;

    private String normalizeCorrelationId(String value) {
        if (value == null || value.isBlank()) {
            return UUID.randomUUID().toString();
        }
        String correlationId = value.trim();
        if (correlationId.length() > MAX_CORRELATION_ID_LENGTH) {
            // The edge accepts up to 128 characters and forwards them verbatim, so an id longer than the history
            // column is a value this service is expected to receive, not a malformed request. Truncate it the way
            // historyCorrelationId already does rather than failing the command it merely labels.
            correlationId = correlationId.substring(0, MAX_CORRELATION_ID_LENGTH);
        }
        return correlationId;
    }

    private String historyCorrelationId(DomainEvent event) {
        String value = event.getCorrelationId();
        if (value == null || value.isBlank()) {
            value = UUID.randomUUID().toString();
        } else {
            value = value.trim();
            if (value.length() > MAX_CORRELATION_ID_LENGTH) {
                value = value.substring(0, MAX_CORRELATION_ID_LENGTH);
            }
        }
        event.setCorrelationId(value);
        return value;
    }

    private String normalizeTrackingReference(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trackingReference = value.trim();
        if (trackingReference.length() > 100) {
            throw new IllegalArgumentException("Tracking reference cannot exceed 100 characters");
        }
        return trackingReference;
    }

    private String safeHistoryReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }

    private String safeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "Inventory is unavailable";
        }
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream().map(item ->
                OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .lineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build()).toList();
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .items(items)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .failureReason(order.getFailureReason())
                .trackingReference(order.getTrackingReference())
                .cancellable(order.getStatus() == Order.Status.PENDING || order.getStatus() == Order.Status.CONFIRMED)
                .walletHoldId(order.getWalletHoldId())
                .walletAmountMinor(order.getWalletAmountMinor())
                .taxRateBps(order.getTaxRateBps())
                .taxAmountMinor(order.getTaxAmountMinor())
                .walletTender(walletTender(order))
                .shipRecipient(order.getShipRecipient())
                .shipLine1(order.getShipLine1())
                .shipLine2(order.getShipLine2())
                .shipCity(order.getShipCity())
                .shipRegion(order.getShipRegion())
                .shipPostalCode(order.getShipPostalCode())
                .shipPhone(order.getShipPhone())
                .shipCountry(order.getShipCountry())
                .returnDaysSnapshot(order.getReturnDaysSnapshot() == null ? 30 : order.getReturnDaysSnapshot())
                .deliveredAt(order.getDeliveredAt())
                .courierNote(order.getCourierNote() == null ? "" : order.getCourierNote())
                .build();
    }

    private void copyShipTo(Order order, AddressBookClient.ShipToAddress shipTo) {
        order.setShipRecipient(shipTo.recipient());
        order.setShipLine1(shipTo.line1());
        order.setShipLine2(blank(shipTo.line2()) ? null : shipTo.line2());
        order.setShipCity(shipTo.city());
        order.setShipRegion(shipTo.region());
        order.setShipPostalCode(shipTo.postalCode());
        order.setShipPhone(shipTo.phone());
        order.setShipCountry(shipTo.country());
    }

    @Transactional(readOnly = true)
    public List<ReconciliationRow> inspectOpenWalletHolds(Instant cutoff, int batchSize) {
        List<WalletLedgerClient.OpenHold> holds = walletLedgerClient.listOpenHolds(cutoff, batchSize);
        if (holds == null || holds.isEmpty()) {
            return List.of();
        }
        List<ReconciliationRow> rows = new ArrayList<>();
        for (WalletLedgerClient.OpenHold hold : holds) {
            if (hold == null || hold.holdId() == null || hold.orderId() == null) {
                continue;
            }
            Optional<Order> found = orderRepository.findById(hold.orderId());
            HoldDisposition disposition = HoldDisposition.of(found.orElse(null));
            rows.add(new ReconciliationRow(
                    hold.holdId(),
                    hold.orderId(),
                    found.map(order -> order.getStatus().name()).orElse("NONE"),
                    disposition.inspectLabel()));
        }
        return List.copyOf(rows);
    }

    public int reconcileOpenWalletHolds(Instant cutoff, int batchSize) {
        List<WalletLedgerClient.OpenHold> holds = walletLedgerClient.listOpenHolds(cutoff, batchSize);
        if (holds == null || holds.isEmpty()) {
            return 0;
        }
        int acted = 0;
        for (WalletLedgerClient.OpenHold hold : holds) {
            if (hold == null || hold.holdId() == null || hold.orderId() == null) {
                continue;
            }
            Optional<Order> found = orderRepository.findById(hold.orderId());
            switch (HoldDisposition.of(found.orElse(null))) {
                case SKIP_PENDING -> {
                }
                case RELEASE -> {
                    walletLedgerClient.releaseHold(hold.holdId(), reconcileReleaseKey(hold.holdId()), "wallet-reconcile");
                    acted++;
                }
                case CAPTURE -> {
                    Order order = found.orElseThrow();
                    try {
                        UUID captureId = walletLedgerClient.captureHold(
                                hold.holdId(), order.getId() + ":capture", "wallet-reconcile");
                        if (order.getWalletCaptureEntryId() == null) {
                            order.setWalletCaptureEntryId(captureId);
                            orderRepository.save(order);
                        }
                        acted++;
                    } catch (RuntimeException exception) {
                        log.error("Open hold {} on order {} status {} could not be captured. The order stays unpaid until capture succeeds.",
                                hold.holdId(), order.getId(), order.getStatus(), exception);
                    }
                }
            }
        }
        return acted;
    }

    private String reconcileReleaseKey(UUID holdId) {
        return holdId + ":reconcile-release";
    }

    private void failAfterCapture(Order order, StockReservedEvent event, String reason) {
        Instant now = Instant.now();
        order.setStatus(Order.Status.FAILED);
        order.setFailureReason(reason);
        order.setUpdatedAt(now);
        OrderFailedEvent failed = new OrderFailedEvent();
        failed.setOrderId(order.getId());
        failed.setUserId(order.getUserId());
        failed.setItems(order.getItems().stream().collect(Collectors.toMap(
                OrderItem::getProductId, OrderItem::getQuantity, Math::addExact, LinkedHashMap::new)));
        failed.setSuccess(false);
        failed.setReason(reason);
        failed.setSchemaVersion(2);
        failed.setOccurredAt(now);
        failed.setCorrelationId(event.getCorrelationId());
        recordHistory(order, failed, Order.Status.PENDING, Order.Status.FAILED, null, "SYSTEM_WALLET", reason);
        addOutbox(order.getId(), kafkaTopicNames.orderEvents(), failed);
    }

    private UUID refundConfirmedCapture(Order order, String correlationId) {
        if (order.getWalletCaptureEntryId() != null) {
            return walletLedgerClient.refundCapture(
                    order.getWalletCaptureEntryId(), order.getId() + ":refund", correlationId);
        }
        if (order.getWalletHoldId() != null) {
            throw new InvalidOrderStateException("Order cannot be cancelled while wallet money stays captured");
        }
        return null;
    }

    private OrderConfirmedEvent confirmedFact(Order order, String correlationId) {
        OrderConfirmedEvent confirmed = new OrderConfirmedEvent();
        confirmed.setOrderId(order.getId());
        confirmed.setUserId(order.getUserId());
        confirmed.setSuccess(true);
        confirmed.setCapturedMinor(order.getWalletAmountMinor());
        confirmed.setTaxMinor(order.getTaxAmountMinor());
        confirmed.setRateBps(order.getTaxRateBps());
        if (order.getWalletAmountMinor() != null && order.getTaxAmountMinor() != null) {
            confirmed.setGoodsMinor(order.getWalletAmountMinor() - order.getTaxAmountMinor());
        }
        confirmed.setWalletCaptureEntryId(order.getWalletCaptureEntryId());
        confirmed.setLines(order.getItems().stream().map(item -> {
            OrderConfirmedEvent.Line line = new OrderConfirmedEvent.Line();
            line.setProductId(item.getProductId());
            line.setQuantity(item.getQuantity());
            return line;
        }).toList());
        confirmed.setShipRecipient(order.getShipRecipient());
        confirmed.setShipLine1(order.getShipLine1());
        confirmed.setShipLine2(order.getShipLine2());
        confirmed.setShipCity(order.getShipCity());
        confirmed.setShipRegion(order.getShipRegion());
        confirmed.setShipPostalCode(order.getShipPostalCode());
        confirmed.setShipPhone(order.getShipPhone());
        confirmed.setShipCountry(order.getShipCountry());
        confirmed.setSchemaVersion(2);
        confirmed.setCorrelationId(correlationId);
        confirmed.setOccurredAt(order.getUpdatedAt());
        return confirmed;
    }

    private void releaseOpenHold(Order order, String correlationId) {
        if (order.getWalletHoldId() == null) {
            return;
        }
        walletLedgerClient.releaseHold(order.getWalletHoldId(), order.getId() + ":release", correlationId);
    }

    private void releaseQuietly(UUID holdId, String idempotencyKey, String correlationId) {
        try {
            walletLedgerClient.releaseHold(holdId, idempotencyKey, correlationId);
        } catch (RuntimeException exception) {
            log.warn("Wallet hold {} could not be released after order persistence failed", holdId, exception);
        }
    }

    private BigDecimal quotedTotal(Map<UUID, Integer> quantities, Map<UUID, StoreQuoteItemResponse> quoteByProduct) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<UUID, Integer> requested : quantities.entrySet()) {
            total = total.add(quoteByProduct.get(requested.getKey()).unitPrice()
                    .multiply(BigDecimal.valueOf(requested.getValue())));
        }
        return total;
    }

    private UUID plannedOrderId(UUID userId, String idempotencyKey) {
        if (idempotencyKey == null) {
            return UUID.randomUUID();
        }
        return UUID.nameUUIDFromBytes((userId + ":" + idempotencyKey).getBytes(StandardCharsets.UTF_8));
    }

    private String walletTender(Order order) {
        if (order.getWalletHoldId() == null) {
            return "NONE";
        }
        if (order.getWalletCaptureEntryId() != null) {
            return "CAPTURED";
        }
        if (order.getStatus() == Order.Status.PENDING) {
            return "HELD";
        }
        return "RELEASED";
    }

    private OrderStatusHistoryResponse toHistoryResponse(OrderStatusHistory history) {
        return OrderStatusHistoryResponse.builder()
                .id(history.getId())
                .orderId(history.getOrderId())
                .eventId(history.getEventId())
                .fromStatus(history.getFromStatus() == null ? null : history.getFromStatus().name())
                .toStatus(history.getToStatus().name())
                .actorUserId(history.getActorUserId())
                .actorRole(history.getActorRole())
                .reason(history.getReason())
                .correlationId(history.getCorrelationId())
                .occurredAt(history.getOccurredAt())
                .recordedAt(history.getRecordedAt())
                .build();
    }
}
