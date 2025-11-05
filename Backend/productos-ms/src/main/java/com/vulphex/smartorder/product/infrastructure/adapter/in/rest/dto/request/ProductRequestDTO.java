package com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class ProductRequestDTO {
    private String uuid;
    @NotBlank(message = "El nombre no puede estar vacío")
    private String name;
    @NotBlank(message = "La descripción no puede estar vacía")
    private String description;
    @NotBlank(message = "La categoría no puede estar vacía")
    private String category;
    @NotNull(message = "Los atributos no pueden ser nulos")
    private Map<String, String> attributes;
    @NotNull(message = "El precio no puede ser nulo")
    private Double price;
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int quantity;
}
