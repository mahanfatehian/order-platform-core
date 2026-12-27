package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CheckoutSheetLineRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetLineResponse;
import com.orderprocessing.orderservice.dto.CheckoutSheetRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.model.CheckoutSheetLineRecord;
import com.orderprocessing.orderservice.model.CheckoutSheetRecord;
import com.orderprocessing.orderservice.repository.CheckoutSheetLineRepository;
import com.orderprocessing.orderservice.repository.CheckoutSheetRepository;
import com.orderprocessing.orderservice.sheet.CheckoutSheet;
import com.orderprocessing.orderservice.sheet.CourierNote;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Saves the sheet a shopper was shown. Saving does not place the order and does not move the wallet.
 */
@Service
public class CheckoutSheetService {
    private final CheckoutSheetRepository sheets;
    private final CheckoutSheetLineRepository lines;

    public CheckoutSheetService(CheckoutSheetRepository sheets, CheckoutSheetLineRepository lines) {
        this.sheets = sheets;
        this.lines = lines;
    }

    @Transactional
    public CheckoutSheetResponse save(UUID userId, CheckoutSheetRequest request) {
        String courierNote = CourierNote.clean(request.courierNote());
        List<CheckoutSheet.LineIn> inputs = request.lines().stream()
                .map(CheckoutSheetService::toLine)
                .toList();
        CheckoutSheet.Result priced = CheckoutSheet.price(inputs, request.rateBps(), request.availableRials(),
                request.shopOpen(), request.minimumRials(), request.maxUnits(), request.browserRials());
        CheckoutSheetRecord record = new CheckoutSheetRecord();
        record.setId(UUID.randomUUID());
        record.setUserId(userId);
        record.setGoodsRials(priced.goodsRials());
        record.setRateBps(priced.rateBps());
        record.setTaxRials(priced.taxRials());
        record.setChargedRials(priced.chargedRials());
        record.setShortfallRials(priced.shortfallRials());
        record.setMinimumRials(priced.minimumRials());
        record.setShopOpen(priced.shopOpen());
        record.setMayPlace(priced.mayPlace());
        record.setProblems(String.join("\n", priced.problems()));
        record.setNotes(String.join("\n", priced.notes()));
        record.setCreatedAt(Instant.now());
        record.setCourierNote(courierNote);
        sheets.save(record);
        for (CheckoutSheet.LineOut line : priced.lines()) {
            CheckoutSheetLineRecord row = new CheckoutSheetLineRecord();
            row.setId(UUID.randomUUID());
            row.setSheetId(record.getId());
            row.setProductId(line.productId());
            row.setName(line.name());
            row.setQuantity(line.quantity());
            row.setLineRials(line.lineRials());
            row.setProblems(String.join("\n", line.problems()));
            lines.save(row);
        }
        return toResponse(record, priced.lines(), priced.notes(), CheckoutSheet.text(priced));
    }

    @Transactional(readOnly = true)
    public List<CheckoutSheetResponse> mine(UUID userId) {
        return sheets.findTop20ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(record -> toResponse(record, storedLines(record.getId()), split(record.getNotes()), storedText(record)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CheckoutSheetResponse> adminQueue() {
        List<CheckoutSheetRecord> rows = sheets.findTop50ByOrderByCreatedAtDesc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        return rows.stream()
                .map(record -> toResponse(record, storedLines(record.getId()), split(record.getNotes()), storedText(record)))
                .toList();
    }

    private List<CheckoutSheet.LineOut> storedLines(UUID sheetId) {
        return lines.findBySheetId(sheetId).stream()
                .map(row -> new CheckoutSheet.LineOut(row.getProductId(), row.getName(), row.getQuantity(),
                        row.getLineRials(), split(row.getProblems())))
                .toList();
    }

    private String storedText(CheckoutSheetRecord record) {
        List<CheckoutSheet.LineOut> lineOuts = storedLines(record.getId());
        CheckoutSheet.Result priced = new CheckoutSheet.Result(lineOuts, record.getGoodsRials(), record.getRateBps(),
                record.getTaxRials(), record.getChargedRials(), record.getShortfallRials(), record.getMinimumRials(),
                record.isShopOpen(), split(record.getProblems()), split(record.getNotes()), record.isMayPlace());
        return CheckoutSheet.text(priced);
    }

    private static CheckoutSheetResponse toResponse(CheckoutSheetRecord record, List<CheckoutSheet.LineOut> lineOuts,
                                                    List<String> notes, String text) {
        List<CheckoutSheetLineResponse> rows = lineOuts.stream()
                .map(line -> new CheckoutSheetLineResponse(line.productId(), line.name(), line.quantity(),
                        line.lineRials(), line.problems()))
                .toList();
        return new CheckoutSheetResponse(record.getId(), record.getGoodsRials(), record.getRateBps(),
                record.getTaxRials(), record.getChargedRials(), record.getShortfallRials(), record.getMinimumRials(),
                record.isShopOpen(), record.isMayPlace(), split(record.getProblems()), notes, rows, text,
                record.getCreatedAt(), record.getCourierNote());
    }

    private static CheckoutSheet.LineIn toLine(CheckoutSheetLineRequest line) {
        return new CheckoutSheet.LineIn(line.productId(), line.name(), line.unitRials(), line.quantity(),
                line.available(), line.active(), line.pictured());
    }

    static List<String> split(String stored) {
        if (stored == null || stored.isBlank()) {
            return List.of();
        }
        return Arrays.stream(stored.split("\n")).filter(line -> !line.isBlank()).toList();
    }
}
