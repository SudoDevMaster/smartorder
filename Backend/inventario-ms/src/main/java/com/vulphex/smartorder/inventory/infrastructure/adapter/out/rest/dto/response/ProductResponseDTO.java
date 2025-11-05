package com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
public class ProductResponseDTO {
    private String uuid;
    private String name;
    private String description;
    private String category;
    private Map<String, String> attributes;
    private Double price;
    private Double quantity;
    private Instant createdAt;
}
