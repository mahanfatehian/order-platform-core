package com.orderprocessing.webui.client;

import com.orderprocessing.webui.config.WebUiProperties;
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

    public byte[] picture(UUID productId, UUID pictureId) {
        return store.get().uri("/api/store/public/products/{id}/pictures/{pictureId}", productId, pictureId)
                .retrieve().body(byte[].class);
    }

    public void replaceWindow(String token, String displayName, String notice, String supportEmail) {
        replaceWindow(token, displayName, notice, supportEmail, null, null);
    }

    public void replaceWindow(String token, String displayName, String notice, String supportEmail,
                              String openDays, Integer returnDays) {
        store.put().uri("/api/store/admin/window")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(java.util.Map.of(
                        "displayName", displayName,
                        "notice", notice == null ? "" : notice,
                        "supportEmail", supportEmail == null ? "" : supportEmail,
                        "openDays", openDays == null ? "MON,TUE,WED,THU,FRI,SAT,SUN" : openDays,
                        "returnDays", returnDays == null ? 30 : returnDays))
                .retrieve().toBodilessEntity();
    }
}
