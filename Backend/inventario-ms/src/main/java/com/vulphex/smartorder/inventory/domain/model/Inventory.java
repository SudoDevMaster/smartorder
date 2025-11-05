package com.vulphex.smartorder.inventory.domain.model;

import com.vulphex.smartorder.inventory.domain.exception.OnlyReservedStockException;
import com.vulphex.smartorder.inventory.domain.exception.OutOfStockException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class Inventory {
    private String id;
    private String uuid;
    private String productUuid;
    private String category;
    private Double quantity;
    private Double reservedQuantity;
    private String wareHouseLocation;
    private String status;

    public void verifyStock() {
        Double availableQuantity = quantity - reservedQuantity;
        if (availableQuantity <= 0) {
            if (reservedQuantity > 0) {
                throw new OnlyReservedStockException("Product with UUID " + productUuid + " only has reserved stock available.");
            }
            throw new OutOfStockException("Product with UUID " + productUuid + " is out of stock.");
        }
    }

    public void validateGeneralFields() {
        if (productUuid == null || productUuid.trim().isEmpty()) {
            throw new IllegalArgumentException("Product UUID cannot be null or empty");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity must be a non-null positive number");
        }

        if (reservedQuantity == null) {
            throw new IllegalArgumentException("Reserved quantity cannot be null");
        }

        if (wareHouseLocation == null || wareHouseLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse location cannot be null or empty");
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
    }

    public void decreseQuantity(Double quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to decrease must be positive");
        }
        if (quantity > this.quantity) {
            throw new IllegalArgumentException("Quantity to decrease exceeds available quantity");
        }
        this.quantity -= quantity;
    }

    public void createUUIDIfNotExists() {
        if (this.uuid == null || this.uuid.trim().isEmpty()) {
            this.uuid =  UUID.randomUUID().toString();
        }
    }

    public void initialStatusDefault() {
        this.status = "AVAILABLE";
    }

    public void verifyStockWithProductQuantity(Double productQuantity) {
        if (productQuantity == null || productQuantity <= 0) {
            throw new IllegalArgumentException("No is possible to update inventory with a product quantity less than or equal to zero");
        }
        if (productQuantity > this.quantity) {
            throw new IllegalArgumentException("No is possible to update inventory with a product quantity greater than available quantity");
        }
        if(productQuantity <= this.reservedQuantity) {
            throw new IllegalArgumentException("No is possible to update inventory with a product quantity less than or equal to reserved quantity");
        }
    }
}
