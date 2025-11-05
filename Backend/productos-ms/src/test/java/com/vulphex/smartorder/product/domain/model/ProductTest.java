package com.vulphex.smartorder.product.domain.model;
import com.vulphex.smartorder.product.domain.exception.OutOfStockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    private Product product;
    private static final String VALID_NAME = "Test Product";
    private static final String VALID_DESCRIPTION = "Test Description";
    private static final String VALID_CATEGORY = "Test Category";
    private static final Double VALID_PRICE = 99.99;
    private static final Double VALID_QUANTITY = 10.0;

    @BeforeEach
    void setUp() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("color", "red");
        attributes.put("size", "M");

        product = Product.builder()
                .id("1")
                .uuid("test-uuid")
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(attributes)
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void validateGeneralFields_Success() {
        assertDoesNotThrow(() -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_NullName_ThrowsException() {
        product = Product.builder()
                .name(null)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_EmptyName_ThrowsException() {
        product = Product.builder()
                .name("")
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_NullDescription_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .description(null)
                .category(VALID_CATEGORY)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_EmptyDescription_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .description("")
                .category(VALID_CATEGORY)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_NullCategory_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(null)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateGeneralFields_EmptyCategory_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category("")
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateGeneralFields());
    }

    @Test
    void validateAttributes_Success() {
        assertDoesNotThrow(() -> product.validateAttributes());
    }

    @Test
    void validateAttributes_NullAttributes_ThrowsException() {
        product = Product.builder()
                .attributes(null)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateAttributes());
    }

    @Test
    void validateAttributes_NullKey_ThrowsException() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put(null, "value");
        product = Product.builder()
                .attributes(attributes)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateAttributes());
    }

    @Test
    void validateAttributes_EmptyKey_ThrowsException() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("", "value");
        product = Product.builder()
                .attributes(attributes)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateAttributes());
    }

    @Test
    void validateAttributes_NullValue_ThrowsException() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("key", null);
        product = Product.builder()
                .attributes(attributes)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateAttributes());
    }

    @Test
    void validateAttributes_EmptyValue_ThrowsException() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("key", "");
        product = Product.builder()
                .attributes(attributes)
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> product.validateAttributes());
    }

    @Test
    void verifyStock_Success() {
        assertDoesNotThrow(() -> product.verifyStock());
    }

    @Test
    void verifyStock_NullQuantity_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .quantity(null)
                .build();

        assertThrows(OutOfStockException.class,
                () -> product.verifyStock());
    }

    @Test
    void verifyStock_ZeroQuantity_ThrowsException() {
        product = Product.builder()
                .name(VALID_NAME)
                .quantity(0.0)
                .build();

        assertThrows(OutOfStockException.class,
                () -> product.verifyStock());
    }

    @Test
    void createUUID_Success() {
        product.createUUID();
        assertNotNull(product.getUuid());
        assertTrue(product.getUuid().length() > 0);
    }

    @Test
    void updateData_Success() {
        Product newData = Product.builder()
                .name("Updated Name")
                .description("Updated Description")
                .category("Updated Category")
                .attributes(Map.of("material", "cotton"))
                .price(199.99)
                .quantity(20.0)
                .build();

        product.updateData(newData);

        assertEquals("Updated Name", product.getName());
        assertEquals("Updated Description", product.getDescription());
        assertEquals("Updated Category", product.getCategory());
        assertEquals("cotton", product.getAttributes().get("material"));
        assertEquals(199.99, product.getPrice());
        assertEquals(20.0, product.getQuantity());
    }

    @Test
    void builder_AllFieldsSet_Success() {
        Instant now = Instant.now();
        Product fullProduct = Product.builder()
                .id("test-id")
                .uuid("test-uuid")
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(Map.of("test", "value"))
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .createdAt(now)
                .build();

        assertNotNull(fullProduct);
        assertEquals("test-id", fullProduct.getId());
        assertEquals("test-uuid", fullProduct.getUuid());
        assertEquals(VALID_NAME, fullProduct.getName());
        assertEquals(VALID_DESCRIPTION, fullProduct.getDescription());
        assertEquals(VALID_CATEGORY, fullProduct.getCategory());
        assertEquals("value", fullProduct.getAttributes().get("test"));
        assertEquals(VALID_PRICE, fullProduct.getPrice());
        assertEquals(VALID_QUANTITY, fullProduct.getQuantity());
        assertEquals(now, fullProduct.getCreatedAt());
    }
}