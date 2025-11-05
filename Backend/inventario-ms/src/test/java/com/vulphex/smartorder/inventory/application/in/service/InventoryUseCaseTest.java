package com.vulphex.smartorder.inventory.application.in.service;

import com.vulphex.smartorder.inventory.application.out.port.IProductClientUseCase;
import com.vulphex.smartorder.inventory.domain.model.Inventory;
import com.vulphex.smartorder.inventory.domain.port.IInventoryService;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.entity.InventoryEntity;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.mapper.IInventoryMapper;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.persistence.repository.IInventoryRepository;
import com.vulphex.smartorder.inventory.application.out.port.IEventMessageUseCase;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response.ProductResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryUseCaseTest {
    @Mock
    private IInventoryService inventoryService;
    @Mock
    private IInventoryMapper inventoryMapper;
    @Mock
    private IInventoryRepository inventoryRepository;
    @Mock
    private IEventMessageUseCase eventMessageUseCase;
    @Mock
    private IProductClientUseCase productClient;

    private InventoryUseCase inventoryUseCase;

    @BeforeEach
    void setUp() {
        inventoryUseCase = new InventoryUseCase(
                inventoryService,
                inventoryMapper,
                inventoryRepository,
                productClient,
                eventMessageUseCase
        );
    }

    @Test
    void whenDecreaseInventory_thenSuccess() {
        // Given
        String productUuid = "123";
        Double quantity = 5.0;

        InventoryEntity inventoryEntity = new InventoryEntity();
        inventoryEntity.setId("1");
        inventoryEntity.setUuid("inv-123");
        inventoryEntity.setProductUuid(productUuid);
        inventoryEntity.setCategory("ELECTRONICS");
        inventoryEntity.setQuantity(10.0);
        inventoryEntity.setReservedQuantity(2.0);
        inventoryEntity.setWareHouseLocation("WAREHOUSE-A");
        inventoryEntity.setStatus("ACTIVE");
        inventoryEntity.setCreatedAt(Instant.now());
        inventoryEntity.setUpdatedAt(Instant.now());

        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid(productUuid)
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        ProductResponseDTO productResponse = ProductResponseDTO.builder()
                .uuid(productUuid)
                .name("Smartphone")
                .description("Latest model smartphone")
                .category("ELECTRONICS")
                .price(699.99)
                .quantity(15.0)
                .createdAt(Instant.now())
                .build();

        when(inventoryRepository.findByProductUuid(productUuid))
                .thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDomain(inventoryEntity))
                .thenReturn(inventory);
        when(productClient.getProductByUuid(productUuid))
                .thenReturn(productResponse);
        when(inventoryMapper.toEntity(any(Inventory.class)))
                .thenReturn(inventoryEntity);
        when(inventoryRepository.save(any(InventoryEntity.class)))
                .thenReturn(inventoryEntity);
        when(inventoryRepository.existsByProductUuid(any())).thenReturn(true);

        // When
        inventoryUseCase.updateInventory(productUuid, quantity);

        // Then
        verify(inventoryRepository).save(any(InventoryEntity.class));
        verify(eventMessageUseCase).sendInventoryEventMessage(
                productUuid,
                quantity.intValue(),
                productResponse.getQuantity().intValue(),
                inventory.getQuantity().intValue()
        );
    }


    @Test
    void whenCreateInventory_thenSuccess() {
        // Given
        InventoryRequestDTO requestDTO = new InventoryRequestDTO();
        InventoryEntity inventoryEntity = new InventoryEntity();
        Inventory inventory = Inventory.builder()
                .productUuid("123-abc")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .build();
        InventoryResponseDTO responseDTO = new InventoryResponseDTO();

        when(inventoryMapper.toDomainRequest(requestDTO)).thenReturn(inventory);
        when(inventoryService.createInventory(inventory)).thenReturn(inventory);
        when(inventoryMapper.toEntity(inventory)).thenReturn(inventoryEntity);
        when(inventoryRepository.save(inventoryEntity)).thenReturn(inventoryEntity);
        when(inventoryMapper.toDomain(inventoryEntity)).thenReturn(inventory);
        when(inventoryMapper.toDTO(inventory)).thenReturn(responseDTO);

        // When
        inventoryUseCase.createInventory(requestDTO);


        // Then
        verify(inventoryMapper).toDomainRequest(requestDTO);
        verify(inventoryService).createInventory(inventory);
        verify(inventoryMapper).toEntity(inventory);
        verify(inventoryRepository).save(inventoryEntity);
        verify(inventoryMapper).toDomain(inventoryEntity);
        verify(inventoryMapper).toDTO(inventory);
    }


    @Test
    void whenGetInventory_thenSuccess() {
        // Given
        String productUuid = "123";

        InventoryEntity inventoryEntity = new InventoryEntity();
        inventoryEntity.setId("1");
        inventoryEntity.setUuid("inv-123");
        inventoryEntity.setProductUuid(productUuid);
        inventoryEntity.setCategory("ELECTRONICS");
        inventoryEntity.setQuantity(10.0);
        inventoryEntity.setReservedQuantity(2.0);
        inventoryEntity.setWareHouseLocation("WAREHOUSE-A");
        inventoryEntity.setStatus("ACTIVE");
        inventoryEntity.setCreatedAt(Instant.now());
        inventoryEntity.setUpdatedAt(Instant.now());

        Inventory inventory = Inventory.builder()
                .uuid("inv-123")
                .productUuid(productUuid)
                .category("ELECTRONICS")
                .quantity(10.0)
                .reservedQuantity(2.0)
                .wareHouseLocation("WAREHOUSE-A")
                .status("ACTIVE")
                .build();

        InventoryResponseDTO expectedResponse = new InventoryResponseDTO();
        expectedResponse.setUuid("inv-123");
        expectedResponse.setProductUuid(productUuid);
        expectedResponse.setCategory("ELECTRONICS");
        expectedResponse.setQuantity(10.0);
        expectedResponse.setReservedQuantity(2.0);
        expectedResponse.setWareHouseLocation("WAREHOUSE-A");
        expectedResponse.setStatus("ACTIVE");

        when(inventoryRepository.existsByProductUuid(productUuid)).thenReturn(true);
        when(inventoryRepository.findByProductUuid(productUuid))
                .thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDomain(inventoryEntity))
                .thenReturn(inventory);
        when(inventoryMapper.toDTO(inventory))
                .thenReturn(expectedResponse);

        // When
        InventoryResponseDTO result = inventoryUseCase.getInventory(productUuid);

        // Then
        assertNotNull(result);
        assertEquals(expectedResponse.getUuid(), result.getUuid());
        assertEquals(expectedResponse.getProductUuid(), result.getProductUuid());
        assertEquals(expectedResponse.getQuantity(), result.getQuantity());
        assertEquals(expectedResponse.getCategory(), result.getCategory());

        verify(inventoryRepository).existsByProductUuid(productUuid);
        verify(inventoryRepository).findByProductUuid(productUuid);
        verify(inventoryMapper).toDomain(inventoryEntity);
        verify(inventoryMapper).toDTO(inventory);
    }

    @Test
    void whenGetInventory_withNonExistentProduct_thenThrowException() {
        // Given
        String productUuid = "non-existent";
        when(inventoryRepository.existsByProductUuid(productUuid)).thenReturn(false);

        // When/Then
        assertThrows(IllegalArgumentException.class, () ->
                inventoryUseCase.getInventory(productUuid)
        );

        verify(inventoryRepository).existsByProductUuid(productUuid);
        verify(inventoryRepository, never()).findByProductUuid(any());
    }

}
