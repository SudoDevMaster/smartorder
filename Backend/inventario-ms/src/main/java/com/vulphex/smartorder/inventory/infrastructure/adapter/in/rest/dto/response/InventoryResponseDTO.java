package com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryResponseDTO {
    private String uuid;
    private String productUuid;
    private String category;
    private Double quantity;
    private Double reservedQuantity;
    private String wareHouseLocation;
    private String status;
}
