package com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryRequestDTO {
    @NotBlank(message = "Product UUID cannot be blank")
    private String productUuid;
    @NotBlank(message = "Category cannot be blank")
    private String category;
    @NotNull(message = "Quantity cannot be null")
    private Double quantity;
    @NotNull(message = "Reserved Quantity cannot be null")
    private Double reservedQuantity;
    @NotBlank(message = "Warehouse Location cannot be null")
    private String wareHouseLocation;
}
