package com.vulphex.smartorder.inventory.application.in.service;

import com.vulphex.smartorder.inventory.application.in.port.IInventoryUseCase;
import com.vulphex.smartorder.inventory.application.out.port.IEventMessageUseCase;
import com.vulphex.smartorder.inventory.domain.model.Inventory;
import com.vulphex.smartorder.inventory.domain.port.IInventoryService;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.mapper.IInventoryMapper;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.repository.IInventoryRepository;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response.ProductResponseDTO;
import com.vulphex.smartorder.inventory.application.out.port.IProductClientUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Log4j2
public class InventoryUseCase implements IInventoryUseCase {
    private final IInventoryService inventoryService;
    private final IInventoryMapper inventoryMapper;
    private final IInventoryRepository inventoryRepository;
    private final IProductClientUseCase productClient;
    private final IEventMessageUseCase eventMessageUseCase;


    @Override
    public InventoryResponseDTO getInventory(String productId) {
        validateInventoryExists(productId);
        return inventoryRepository.findByProductUuid(productId)
                .map(inventoryMapper::toDomain)
                .map(inventoryMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for product ID: " + productId));
    }

    @Override
    @Transactional
    public void updateInventory(String productId, Double valueUpdateInventory) {
        validateInventoryExists(productId);
        inventoryRepository.findByProductUuid(productId).ifPresent(inventoryEntity -> {
            Inventory inventory = inventoryMapper.toDomain(inventoryEntity);
            ProductResponseDTO responseDTO = productClient.getProductByUuid(productId);
            validateProductExist(productId, responseDTO);
            inventoryService.updateInventory(inventory,valueUpdateInventory, responseDTO.getQuantity());
            eventMessageUseCase.sendInventoryEventMessage(
                    productId,
                    valueUpdateInventory.intValue(),
                    responseDTO.getQuantity().intValue(),
                    inventory.getQuantity().intValue()
            );
            inventoryRepository.save(inventoryMapper.toEntity(inventory));
        });
    }



    @Override
    public InventoryResponseDTO createInventory(InventoryRequestDTO responseDTO) {
        return inventoryMapper.toDTO(
                inventoryMapper.toDomain(
                        inventoryRepository.save(
                                inventoryMapper.toEntity(
                                        inventoryService.createInventory(
                                                inventoryMapper.toDomainRequest(responseDTO))))));
    }


    private void validateInventoryExists(String productId) {
         if(!inventoryRepository.existsByProductUuid(productId)){
             throw new IllegalArgumentException("Inventory not found for product ID: " + productId);
         }
    }

    private void validateProductExist(String productId, ProductResponseDTO responseDTO) {
        log.info("Fetched product data with endpoint product: {}", responseDTO);
        if (responseDTO == null) {
            throw new IllegalArgumentException("Product not found for ID: " + productId);
        }
    }
}
