package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.CareLineResponse;
import com.orderprocessing.storeservice.dto.ProductWeightResponse;
import com.orderprocessing.storeservice.dto.PublicProductResponse;
import com.orderprocessing.storeservice.dto.PublicShelfResponse;
import com.orderprocessing.storeservice.dto.ShopWindowResponse;
import com.orderprocessing.storeservice.model.ProductPicture;
import com.orderprocessing.storeservice.service.CareLineService;
import com.orderprocessing.storeservice.service.ProductWeightService;
import com.orderprocessing.storeservice.service.ProductPictureService;
import com.orderprocessing.storeservice.service.PublicShelfService;
import com.orderprocessing.storeservice.service.ShopWindowService;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/store/public")
@Validated
public class PublicStoreController {
    private final PublicShelfService shelf;
    private final ShopWindowService window;
    private final ProductPictureService pictures;
    private final CareLineService careLines;
    private final ProductWeightService weights;

    public PublicStoreController(PublicShelfService shelf, ShopWindowService window, ProductPictureService pictures,
                                 CareLineService careLines, ProductWeightService weights) {
        this.shelf = shelf;
        this.window = window;
        this.pictures = pictures;
        this.careLines = careLines;
        this.weights = weights;
    }

    @GetMapping("/window")
    public ShopWindowResponse window() {
        return window.read();
    }

    @GetMapping("/shelf")
    public PublicShelfResponse shelf(
            @RequestParam(defaultValue = "") @Size(max = 80) String q,
            @RequestParam(defaultValue = "") @Size(max = 80) String category,
            @RequestParam(defaultValue = "false") boolean inStock,
            @RequestParam(defaultValue = "0") int page) {
        return shelf.shelf(q, category, inStock, page);
    }

    @GetMapping("/products/{id}")
    public PublicProductResponse product(@PathVariable UUID id) {
        return shelf.product(id);
    }

    @GetMapping("/products/{id}/care")
    public CareLineResponse care(@PathVariable UUID id) {
        return careLines.publicRead(id);
    }

    @GetMapping("/products/{id}/weight")
    public ProductWeightResponse weight(@PathVariable UUID id) {
        return weights.publicRead(id);
    }

    @GetMapping("/products/{id}/pictures/{pictureId}")
    public ResponseEntity<byte[]> picture(@PathVariable UUID id, @PathVariable UUID pictureId) {
        shelf.product(id);
        ProductPicture picture = pictures.load(id, pictureId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(picture.getContentType()))
                .body(picture.getBytes());
    }
}
