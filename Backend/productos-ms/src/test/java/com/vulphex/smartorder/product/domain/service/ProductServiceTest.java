package com.vulphex.smartorder.product.domain.service;

import com.vulphex.smartorder.product.domain.exception.OutOfStockException;
import com.vulphex.smartorder.product.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    private Product validProduct;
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

        validProduct = Product.builder()
                .uuid("existing-uuid")
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(attributes)
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .build();
    }

    @Test
    void createProduct_Success() {
        // Act
        Product result = productService.createProduct(validProduct);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getUuid());
        assertEquals(VALID_NAME, result.getName());
        assertEquals(VALID_DESCRIPTION, result.getDescription());
        assertEquals(VALID_CATEGORY, result.getCategory());
        assertEquals(VALID_PRICE, result.getPrice());
        assertEquals(VALID_QUANTITY, result.getQuantity());
    }

    @Test
    void createProduct_InvalidGeneralFields_ThrowsException() {
        // Arrange
        Product invalidProduct = Product.builder()
                .name("")
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(new HashMap<>())
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_InvalidAttributes_ThrowsException() {
        // Arrange
        Map<String, String> invalidAttributes = new HashMap<>();
        invalidAttributes.put("", "value");

        Product invalidProduct = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(invalidAttributes)
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.createProduct(invalidProduct));
    }

    @Test
    void createProduct_OutOfStock_ThrowsException() {
        // Arrange
        Product invalidProduct = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(new HashMap<>())
                .price(VALID_PRICE)
                .quantity(0.0)
                .build();

        // Act & Assert
        assertThrows(OutOfStockException.class,
                () -> productService.createProduct(invalidProduct));
    }

    @Test
    void updateProduct_Success() {
        // Arrange
        Product existingProduct = validProduct;

        Product updateData = Product.builder()
                .name("Updated Name")
                .description("Updated Description")
                .category("Updated Category")
                .attributes(Map.of("material", "cotton"))
                .price(199.99)
                .quantity(20.0)
                .build();

        // Act
        Product result = productService.updateProduct(existingProduct, updateData);

        // Assert
        assertNotNull(result);
        assertEquals("existing-uuid", result.getUuid());
        assertEquals("Updated Name", result.getName());
        assertEquals("Updated Description", result.getDescription());
        assertEquals("Updated Category", result.getCategory());
        assertEquals("cotton", result.getAttributes().get("material"));
        assertEquals(199.99, result.getPrice());
        assertEquals(20.0, result.getQuantity());
    }

    @Test
    void updateProduct_InvalidGeneralFields_ThrowsException() {
        // Arrange
        Product existingProduct = validProduct;
        Product updateData = Product.builder()
                .name("")
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(new HashMap<>())
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(existingProduct, updateData));
    }

    @Test
    void updateProduct_InvalidAttributes_ThrowsException() {
        // Arrange
        Product existingProduct = validProduct;
        Map<String, String> invalidAttributes = new HashMap<>();
        invalidAttributes.put(null, "value");

        Product updateData = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(invalidAttributes)
                .price(VALID_PRICE)
                .quantity(VALID_QUANTITY)
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(existingProduct, updateData));
    }

    @Test
    void updateProduct_OutOfStock_ThrowsException() {
        // Arrange
        Product existingProduct = validProduct;
        Product updateData = Product.builder()
                .name(VALID_NAME)
                .description(VALID_DESCRIPTION)
                .category(VALID_CATEGORY)
                .attributes(new HashMap<>())
                .price(VALID_PRICE)
                .quantity(0.0)
                .build();

        // Act & Assert
        assertThrows(OutOfStockException.class,
                () -> productService.updateProduct(existingProduct, updateData));
    }
}
