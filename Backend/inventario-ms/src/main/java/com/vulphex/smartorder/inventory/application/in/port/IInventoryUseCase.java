package com.vulphex.smartorder.inventory.application.in.port;

import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;

public interface IInventoryUseCase {
    InventoryResponseDTO getInventory(String productId);
    void updateInventory(String productId, Double valueUpdateInventory);
    InventoryResponseDTO createInventory(InventoryRequestDTO requestDTO);
}
