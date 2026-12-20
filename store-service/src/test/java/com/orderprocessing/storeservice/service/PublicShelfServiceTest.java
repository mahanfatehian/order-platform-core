package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PageResponse;
import com.orderprocessing.storeservice.dto.ProductDTO;
import com.orderprocessing.storeservice.dto.ShopWindowResponse;
import com.orderprocessing.storeservice.exception.ResourceNotFoundException;
import com.orderprocessing.storeservice.model.ProductCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicShelfServiceTest {
    @Mock ProductService products;
    @Mock CategoryService categories;
    @Mock ShopWindowService window;
    @InjectMocks PublicShelfService shelf;

    @Test
    void anInactiveProductIsNotOnTheShelf() {
        ProductDTO hidden = product("Old lamp", false);
        ProductDTO shown = product("Desk lamp", true);
        when(window.read()).thenReturn(new ShopWindowResponse("Shop", "", ""));
        when(categories.list()).thenReturn(List.of(category("Lamps")));
        when(products.getCatalog(anyString(), anyBoolean(), any()))
                .thenReturn(new PageResponse<>(List.of(hidden, shown), 0, 48, 2, 1, true, true));
        assertThat(shelf.shelf("", "", false).products()).extracting(row -> row.name())
                .containsExactly("Desk lamp");
    }

    @Test
    void aCategoryFilterKeepsOnlyThatShelf() {
        when(window.read()).thenReturn(new ShopWindowResponse("Shop", "", ""));
        when(categories.list()).thenReturn(List.of());
        when(products.getCatalog(anyString(), anyBoolean(), any())).thenReturn(new PageResponse<>(
                List.of(product("Desk lamp", true, "Lamps"), product("Mug", true, "Kitchen")),
                0, 48, 2, 1, true, true));
        assertThat(shelf.shelf("", "Lamps", false).products()).extracting(row -> row.name())
                .containsExactly("Desk lamp");
    }

    @Test
    void aLaterPageAsksTheCatalogForThatPage() {
        when(window.read()).thenReturn(new ShopWindowResponse("Shop", "", ""));
        when(categories.list()).thenReturn(List.of());
        when(products.getCatalog(anyString(), anyBoolean(), any())).thenReturn(new PageResponse<>(
                List.of(product("Page two", true)), 1, 48, 49, 2, false, true));
        assertThat(shelf.shelf("", "", false, 1).products()).extracting(row -> row.name())
                .containsExactly("Page two");
        assertThat(shelf.shelf("", "", false, 1).truncated()).isFalse();
    }

    @Test
    void aProductWithoutAPictureIsNotOnThePublicShelf() {
        ProductDTO bare = product("Bare lamp", true);
        bare.setPictureId(null);
        when(window.read()).thenReturn(new ShopWindowResponse("Shop", "", ""));
        when(categories.list()).thenReturn(List.of());
        when(products.getCatalog(anyString(), anyBoolean(), any()))
                .thenReturn(new PageResponse<>(List.of(bare), 0, 48, 1, 1, true, true));
        assertThat(shelf.shelf("", "", false).products()).isEmpty();
    }

    @Test
    void anUnknownProductIsNotPublic() {
        when(products.getCatalogProduct(any())).thenThrow(new ResourceNotFoundException("Product not found"));
        assertThatThrownBy(() -> shelf.product(UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static ProductDTO product(String name, boolean active) {
        return product(name, active, "Lamps");
    }

    private static ProductDTO product(String name, boolean active, String category) {
        ProductDTO product = new ProductDTO();
        product.setId(UUID.randomUUID());
        product.setName(name);
        product.setDescription("A lamp");
        product.setPrice(new BigDecimal("120000"));
        product.setCategory(category);
        product.setActive(active);
        product.setAvailableQuantity(3);
        product.setPictureId(UUID.randomUUID());
        return product;
    }

    private static ProductCategory category(String name) {
        ProductCategory category = new ProductCategory();
        category.setName(name);
        return category;
    }
}
