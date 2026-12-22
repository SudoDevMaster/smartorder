package com.vulphex.smartorder.inventory.domain.service;


import com.vulphex.smartorder.inventory.domain.model.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService();
    }

    @Test
    void whenUpdateInventory_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        Double valueUpdateInventory = 3.0;

        // When
        Inventory result = inventoryService.updateInventory(inventory, valueUpdateInventory);

        // Then
        assertNotNull(result);
        assertEquals(7.0, result.getQuantity()); // 10 - 3 = 7
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    void whenUpdateInventory_withInvalidQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        Double valueUpdateInventory = 11.0; // More than available quantity

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.updateInventory(inventory, valueUpdateInventory)
        );
    }

    @Test
    void whenCreateInventory_thenSuccess() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(3.0)
                .wareHouseLocation("WAREHOUSE-A")
                .build();

        // When
        Inventory result = inventoryService.createInventory(inventory);

        // Then
        assertNotNull(result);
        assertNotNull(result.getUuid());
        assertEquals("AVAILABLE", result.getStatus());
        assertEquals(3.0, result.getReservedQuantity());
        assertEquals(10.0, result.getQuantity());
        assertEquals("WAREHOUSE-A", result.getWareHouseLocation());
    }

    @Test
    void whenCreateInventory_withInvalidQuantity_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(-1.0)
                .wareHouseLocation("WAREHOUSE-A")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.createInventory(inventory)
        );
    }

    @Test
    void whenCreateInventory_withMissingRequiredFields_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .productUuid("prod-123")
                .quantity(10.0)
                // Missing category and wareHouseLocation
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.createInventory(inventory)
        );
    }

    @Test
    void whenUpdateInventory_severalTimes_thenKeepDecreasing() {
        // Given
        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When
        inventoryService.updateInventory(inventory, 3.0);
        inventoryService.updateInventory(inventory, 4.0);

        // Then
        assertEquals(3.0, inventory.getQuantity());
    }

    @Test
    void whenUpdateInventory_withReservedStock_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.updateInventory(inventory, 9.0)
        );
    }

    @Test
    void whenUpdateInventory_withNegativeUpdateValue_thenThrowException() {
        // Given
        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid("prod-123")
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(0.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        Double valueUpdateInventory = -5.0;

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.updateInventory(inventory, valueUpdateInventory)
        );
    }
}
