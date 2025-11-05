package com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.port;

import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Inventory", description = "API para la gestión de inventario")
@CrossOrigin(origins = "http://localhost:4300")
@RequestMapping("/inventory")
public interface IInventoryApi {

    @Operation(summary = "Obtener inventario por ID de producto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventario encontrado",
                    content = @Content(schema = @Schema(implementation = InventoryResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    ResponseEntity<InventoryResponseDTO> getInventory(
            @Parameter(description = "ID del producto", required = true)
            @PathVariable String productId
    );

    @Operation(summary = "Actualizar cantidad en inventario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventario actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Inventario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    ResponseEntity<String> updateInventory(
            @Parameter(description = "ID del producto", required = true)
            @PathVariable String productId,
            @Parameter(description = "Valor a actualizar en el inventario", required = true)
            @RequestParam Double valueUpdateInventory
    );

    @Operation(summary = "Crear nuevo inventario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Inventario creado",
                    content = @Content(schema = @Schema(implementation = InventoryRequestDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    ResponseEntity<InventoryResponseDTO> createInventory(
            @Parameter(description = "Datos del inventario a crear", required = true)
            @Valid @RequestBody InventoryRequestDTO requestDTO
    );
}