package com.orderprocessing.webui.client;

import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.dto.CareLineView;
import com.orderprocessing.webui.dto.PublicProductView;
import com.orderprocessing.webui.dto.PublicShelfView;
import com.orderprocessing.webui.dto.ShopWindowView;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@Component
public class PublicStoreClient {
    private final RestClient store;

    public PublicStoreClient(RestClient.Builder builder, WebUiProperties properties) {
        this.store = builder.baseUrl(properties.getServices().getStoreUrl()).build();
    }

    public ShopWindowView window() {
        return store.get().uri("/api/store/public/window").retrieve().body(ShopWindowView.class);
    }

    public PublicShelfView shelf(String query, String category, boolean inStock) {
        return shelf(query, category, inStock, 0);
    }

    public PublicShelfView shelf(String query, String category, boolean inStock, int page) {
        String uri = UriComponentsBuilder.fromPath("/api/store/public/shelf")
                .queryParam("q", query == null ? "" : query)
                .queryParam("category", category == null ? "" : category)
                .queryParam("inStock", inStock)
                .queryParam("page", Math.max(0, page))
                .build().encode().toUriString();
        return store.get().uri(uri).retrieve().body(new ParameterizedTypeReference<>() { });
    }

    public PublicProductView product(UUID id) {
        return store.get().uri("/api/store/public/products/{id}", id).retrieve().body(PublicProductView.class);
    }

    public CareLineView care(UUID id) {
        CareLineView body = store.get().uri("/api/store/public/products/{id}/care", id)
                .retrieve().body(CareLineView.class);
        return body == null ? new CareLineView(id, "") : body;
    }

    public com.orderprocessing.webui.dto.ProductWeightView weight(UUID id) {
        com.orderprocessing.webui.dto.ProductWeightView body = store.get()
                .uri("/api/store/public/products/{id}/weight", id)
                .retrieve().body(com.orderprocessing.webui.dto.ProductWeightView.class);
        return body == null ? new com.orderprocessing.webui.dto.ProductWeightView(id, 0, false) : body;
    }

    public byte[] picture(UUID productId, UUID pictureId) {
        return store.get().uri("/api/store/public/products/{id}/pictures/{pictureId}", productId, pictureId)
                .retrieve().body(byte[].class);
    }

    public void replaceWindow(String token, String displayName, String notice, String supportEmail) {
        replaceWindow(token, displayName, notice, supportEmail, null, null);
    }

    public void replaceWindow(String token, String displayName, String notice, String supportEmail,
                              String openDays, Integer returnDays) {
        replaceWindow(token, displayName, notice, supportEmail, openDays, returnDays, null, null);
    }

    public void replaceWindow(String token, String displayName, String notice, String supportEmail,
                              String openDays, Integer returnDays, Long minOrderRials, Integer maxUnits) {
        java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("displayName", displayName);
        body.put("notice", notice == null ? "" : notice);
        body.put("supportEmail", supportEmail == null ? "" : supportEmail);
        body.put("openDays", openDays == null ? "MON,TUE,WED,THU,FRI,SAT,SUN" : openDays);
        body.put("returnDays", returnDays == null ? 30 : returnDays);
        if (minOrderRials != null) {
            body.put("minOrderRials", minOrderRials);
        }
        if (maxUnits != null) {
            body.put("maxUnits", maxUnits);
        }
        store.put().uri("/api/store/admin/window")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve().toBodilessEntity();
    }
}
