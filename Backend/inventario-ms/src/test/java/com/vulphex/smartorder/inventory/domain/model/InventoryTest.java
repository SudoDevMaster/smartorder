package com.vulphex.smartorder.inventory.domain.model;

import com.vulphex.smartorder.inventory.domain.exception.OnlyReservedStockException;
import com.vulphex.smartorder.inventory.domain.exception.OutOfStockException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    @Test
    void whenVerifyStock_withAvailableStock_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(5.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertDoesNotThrow(inventory::verifyStock);
    }

    @Test
    void whenVerifyStock_withOnlyReservedStock_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(10.0)
                .build();

        // When/Then
        assertThrows(OnlyReservedStockException.class, inventory::verifyStock);
    }

    @Test
    void whenVerifyStock_withNoStock_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(0.0)
                .reservedQuantity(0.0)
                .build();

        // When/Then
        assertThrows(OutOfStockException.class, inventory::verifyStock);
    }

    @Test
    void whenValidateGeneralFields_withValidData_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertDoesNotThrow(inventory::validateGeneralFields);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void whenValidateGeneralFields_withInvalidProductUuid_thenThrowException(String productUuid) {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid(productUuid)
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void whenValidateGeneralFields_withInvalidCategory_thenThrowException(String category) {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category(category)
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @Test
    void whenValidateGeneralFields_withNegativeQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(-1.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @Test
    void whenValidateGeneralFields_withNullQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(null)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @Test
    void whenValidateGeneralFields_withNullReservedQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(null)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void whenValidateGeneralFields_withInvalidWarehouseLocation_thenThrowException(String location) {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation(location)
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void whenValidateGeneralFields_withInvalidStatus_thenThrowException(String status) {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status(status)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, inventory::validateGeneralFields);
    }

    @Test
    void whenDecreaseQuantity_withValidAmount_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .build();

        // When
        inventory.decreseQuantity(5.0);

        // Then
        assertEquals(5.0, inventory.getQuantity());
    }

    @Test
    void whenDecreaseQuantity_withNegativeAmount_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.decreseQuantity(-1.0)
        );
    }

    @Test
    void whenDecreaseQuantity_withExcessAmount_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.decreseQuantity(11.0)
        );
    }

    @Test
    void whenCreateUUIDIfNotExists_withNoUUID_thenCreateNew() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .build();

        // When
        inventory.createUUIDIfNotExists();

        // Then
        assertNotNull(inventory.getUuid());
        assertFalse(inventory.getUuid().trim().isEmpty());
    }

    @Test
    void whenCreateUUIDIfNotExists_withExistingUUID_thenKeepSame() {
        // Given
        String existingUuid = "existing-uuid";
        Inventory inventory = Inventory.builder()
                .uuid(existingUuid)
                .productUuid("123")
                .build();

        // When
        inventory.createUUIDIfNotExists();

        // Then
        assertEquals(existingUuid, inventory.getUuid());
    }

    @Test
    void whenInitialStatusDefault_thenSetAvailable() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .build();

        // When
        inventory.initialStatusDefault();

        // Then
        assertEquals("AVAILABLE", inventory.getStatus());
    }

    @Test
    void whenVerifyStockWithProductQuantity_withValidQuantity_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .build();

        // When/Then
        assertDoesNotThrow(() -> inventory.verifyStockWithProductQuantity(5.0));
    }

    @Test
    void whenVerifyStockWithProductQuantity_withNullQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.verifyStockWithProductQuantity(null)
        );
    }

    @Test
    void whenVerifyStockWithProductQuantity_withZeroQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.verifyStockWithProductQuantity(0.0)
        );
    }

    @Test
    void whenVerifyStockWithProductQuantity_withExcessQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.verifyStockWithProductQuantity(11.0)
        );
    }

    @Test
    void whenVerifyStockWithProductQuantity_withLessThanReservedQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("123")
                .quantity(10.0)
                .reservedQuantity(5.0)
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventory.verifyStockWithProductQuantity(4.0)
        );
    }
}
