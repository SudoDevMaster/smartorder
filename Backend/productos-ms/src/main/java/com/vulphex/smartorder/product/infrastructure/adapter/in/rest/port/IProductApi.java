package com.vulphex.smartorder.product.infrastructure.adapter.in.rest.port;

import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Product", description = "API para la gestión de productos")
@RequestMapping("/product")
public interface IProductApi {

    @PostMapping
    @Operation(summary = "Create a new product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    ResponseEntity<?> createProduct(@Valid @RequestBody ProductRequestDTO requestDTO);

    @GetMapping("/{uuid}")
    @Operation(summary = "Get a product by UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<?> getProductByUuid(@PathVariable String uuid);

    @GetMapping
    @Operation(summary = "Get all products with pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    ResponseEntity<?> getAllProducts(
            @Parameter(description = "Page number") @PathVariable int page,
            @Parameter(description = "Page size") @PathVariable int size
    );

    @DeleteMapping("/{uuid}")
    @Operation(summary = "Delete a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<?> deleteProduct(@PathVariable String uuid);

    @PutMapping
    @Operation(summary = "Update a product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    ResponseEntity<?> updateProduct(@Valid @RequestBody ProductRequestDTO requestDTO);
}
