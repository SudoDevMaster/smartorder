package com.vulphex.smartorder.inventory.infraestructure.adapter.in.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vulphex.smartorder.inventory.application.in.port.IInventoryUseCase;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.controller.InventoryController;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.request.InventoryRequestDTO;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.dto.response.InventoryResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InventoryController.class)
@Import(TestSecurityConfig.class)
class InventoryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IInventoryUseCase inventoryUseCase;

    @Value("${security.api.secret}")
    private String apiSecret;

    @Test
    void whenGetInventory_thenSuccess() throws Exception {
        // Given
        String productId = "123";
        InventoryResponseDTO responseDTO = new InventoryResponseDTO();
        responseDTO.setUuid("inv-123");
        responseDTO.setProductUuid(productId);
        responseDTO.setCategory("ELECTRONICS");
        responseDTO.setQuantity(10.0);
        responseDTO.setReservedQuantity(2.0);
        responseDTO.setWareHouseLocation("WAREHOUSE-A");
        responseDTO.setStatus("ACTIVE");

        when(inventoryUseCase.getInventory(productId)).thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(get("/inventory/{productId}", productId)
                        .header("X-API-SECRET", apiSecret)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.uuid").value("inv-123"))
                .andExpect(jsonPath("$.productUuid").value(productId))
                .andExpect(jsonPath("$.quantity").value(10.0));

        verify(inventoryUseCase).getInventory(productId);
    }

    @Test
    void whenUpdateInventory_thenSuccess() throws Exception {
        // Given
        String productId = "123";
        Double valueUpdateInventory = 5.0;

        // When & Then
        mockMvc.perform(patch("/inventory/{productId}", productId)
                        .header("X-API-SECRET", apiSecret)
                        .param("valueUpdateInventory", valueUpdateInventory.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Inventory updated successfully"));

        verify(inventoryUseCase).updateInventory(productId, valueUpdateInventory);
    }

    @Test
    void whenCreateInventory_thenSuccess() throws Exception {
        // Given
        InventoryRequestDTO requestDTO = new InventoryRequestDTO();
        requestDTO.setProductUuid("123");
        requestDTO.setCategory("ELECTRONICS");
        requestDTO.setQuantity(10.0);
        requestDTO.setReservedQuantity(5.0);
        requestDTO.setWareHouseLocation("WAREHOUSE-A");

        InventoryResponseDTO responseDTO = new InventoryResponseDTO();
        responseDTO.setUuid("inv-123");
        responseDTO.setProductUuid("123");
        responseDTO.setCategory("ELECTRONICS");
        responseDTO.setQuantity(10.0);
        responseDTO.setReservedQuantity(0.0);
        responseDTO.setWareHouseLocation("WAREHOUSE-A");
        responseDTO.setStatus("ACTIVE");

        when(inventoryUseCase.createInventory(any(InventoryRequestDTO.class)))
                .thenReturn(responseDTO);

        // When & Then
        mockMvc.perform(post("/inventory")
                        .header("X-API-SECRET", apiSecret)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.uuid").value("inv-123"))
                .andExpect(jsonPath("$.productUuid").value("123"))
                .andExpect(jsonPath("$.quantity").value(10.0));

        verify(inventoryUseCase).createInventory(any(InventoryRequestDTO.class));
    }

    @Test
    void whenGetInventory_withInvalidProductId_thenBadRequest() throws Exception {
        // Given
        String productId = "invalid-id";
        when(inventoryUseCase.getInventory(productId))
                .thenThrow(new IllegalArgumentException("Product not found"));

        // When & Then
        mockMvc.perform(get("/inventory/{productId}", productId)
                        .header("X-API-SECRET", apiSecret)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(inventoryUseCase).getInventory(productId);
    }

    @Test
    void whenUpdateInventory_withInvalidValue_thenBadRequest() throws Exception {
        // Given
        String productId = "123";
        Double invalidValue = -5.0;

        doThrow(new IllegalArgumentException("Invalid quantity"))
                .when(inventoryUseCase).updateInventory(productId, invalidValue);

        // When & Then
        mockMvc.perform(patch("/inventory/{productId}", productId)
                        .header("X-API-SECRET", apiSecret)
                        .param("valueUpdateInventory", invalidValue.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(inventoryUseCase).updateInventory(productId, invalidValue);
    }

    @Test
    void whenCreateInventory_withInvalidRequest_thenBadRequest() throws Exception {
        // Given
        InventoryRequestDTO invalidRequest = new InventoryRequestDTO(); // Empty request

        invalidRequest.setProductUuid(null);
        invalidRequest.setCategory(null);
        invalidRequest.setQuantity(-10.0);
        invalidRequest.setWareHouseLocation(null);

        // When & Then
        mockMvc.perform(post("/inventory")
                        .header("X-API-SECRET", apiSecret)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
