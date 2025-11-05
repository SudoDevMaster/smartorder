package com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.controller;

import com.vulphex.smartorder.inventory.application.in.port.IInventoryUseCase;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.port.IInventoryApi;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@AllArgsConstructor
public class InventoryController implements IInventoryApi {

    private final IInventoryUseCase inventoryUseCase;

    @Override
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponseDTO> getInventory(@PathVariable String productId) {
        return ResponseEntity.ok(inventoryUseCase.getInventory(productId));
    }

    @Override
    @PatchMapping("/{productId}")
    public ResponseEntity<String> updateInventory(
            @PathVariable String productId,
            @RequestParam Double valueUpdateInventory
    ){
        inventoryUseCase.updateInventory(productId, valueUpdateInventory);
        return ResponseEntity.ok("Inventory updated successfully");
    }

    @Override
    @PostMapping
    public ResponseEntity<InventoryResponseDTO> createInventory( @Valid @RequestBody InventoryRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryUseCase.createInventory(requestDTO));
    }


}