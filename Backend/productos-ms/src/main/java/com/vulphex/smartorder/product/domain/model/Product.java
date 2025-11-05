package com.vulphex.smartorder.product.domain.model;

import com.vulphex.smartorder.product.domain.exception.OutOfStockException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class Product {
    private String id;
    private String uuid;
    private String name;
    private String description;
    private String category;
    private Map<String, String> attributes; // generales
    private Double price;
    private Double quantity;
    private Instant createdAt;

    public void validateGeneralFields() {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty.");
        }
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("Product description cannot be null or empty.");
        }
        if (category == null || category.isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be null or empty.");
        }
    }

    public void validateAttributes() {
        if (attributes == null) {
            throw new IllegalArgumentException("Product attributes cannot be null.");
        }
        attributes.forEach((key, value) -> {
            if (key == null || key.isEmpty()) {
                throw new IllegalArgumentException("Attribute key cannot be null or empty.");
            }
            if (value == null || value.isEmpty()) {
                throw new IllegalArgumentException("Attribute value cannot be null or empty.");
            }
        });
    }

    public void verifyStock() {
        if (this.quantity == null) {
            throw new OutOfStockException("Product stock is not defined for product: " + name);
        }
        if (this.quantity == 0) {
            throw new OutOfStockException("Product is out of stock: " + name);
        }
    }

    public void createUUID() {
        this.uuid = UUID.randomUUID().toString();
    }

    public void updateData(Product updatedProduct) {
        this.name = updatedProduct.getName();
        this.description = updatedProduct.getDescription();
        this.category = updatedProduct.getCategory();
        this.attributes = updatedProduct.getAttributes();
        this.price = updatedProduct.getPrice();
        this.quantity = updatedProduct.getQuantity();
    }

}
