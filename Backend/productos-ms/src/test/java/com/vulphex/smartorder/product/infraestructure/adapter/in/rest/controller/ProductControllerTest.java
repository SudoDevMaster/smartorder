package com.vulphex.smartorder.product.infraestructure.adapter.in.rest.controller;

import com.vulphex.smartorder.product.application.port.IProductUseCase;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.controller.ProductController;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductPaginationResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private IProductUseCase productUseCase;

    @InjectMocks
    private ProductController productController;

    private ProductRequestDTO requestDTO;
    private ProductResponseDTO responseDTO;
    private ProductPaginationResponseDTO<ProductResponseDTO> paginationResponse;

    @BeforeEach
    void setUp() {
        requestDTO = new ProductRequestDTO();
        requestDTO.setName("Test Product");
        requestDTO.setDescription("Test Description");
        requestDTO.setCategory("Test Category");
        requestDTO.setPrice(99.99);
        requestDTO.setQuantity(10);

        responseDTO = ProductResponseDTO.builder()
                .uuid("test-uuid")
                .name("Test Product")
                .description("Test Description")
                .category("Test Category")
                .price(99.99)
                .quantity(10.0)
                .build();

        paginationResponse = ProductPaginationResponseDTO.<ProductResponseDTO>builder()
                .content(List.of(responseDTO))
                .page(0)
                .size(10)
                .totalElements(1L)
                .totalPages(1)
                .build();
    }

    @Test
    void createProduct_Success() {
        // Arrange
        when(productUseCase.createProduct(any(ProductRequestDTO.class)))
                .thenReturn(responseDTO);

        // Act
        ResponseEntity<?> response = productController.createProduct(requestDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responseDTO, response.getBody());
        verify(productUseCase).createProduct(requestDTO);
    }

    @Test
    void getProductByUuid_Success() {
        // Arrange
        when(productUseCase.getProductByUuid(anyString()))
                .thenReturn(responseDTO);

        // Act
        ResponseEntity<?> response = productController.getProductByUuid("test-uuid");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responseDTO, response.getBody());
        verify(productUseCase).getProductByUuid("test-uuid");
    }

    @Test
    void getAllProducts_Success() {
        // Arrange
        when(productUseCase.getAllProducts(anyInt(), anyInt()))
                .thenReturn((ProductPaginationResponseDTO) paginationResponse);

        // Act
        ResponseEntity<?> response = productController.getAllProducts(0, 10);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(paginationResponse, response.getBody());
        verify(productUseCase).getAllProducts(0, 10);
    }

    @Test
    void deleteProduct_Success() {
        // Arrange
        doNothing().when(productUseCase).deleteProduct(anyString());

        // Act
        ResponseEntity<?> response = productController.deleteProduct("test-uuid");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(productUseCase).deleteProduct("test-uuid");
    }

    @Test
    void updateProduct_Success() {
        // Arrange
        when(productUseCase.updateProduct(any(ProductRequestDTO.class)))
                .thenReturn(responseDTO);

        // Act
        ResponseEntity<?> response = productController.updateProduct(requestDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(responseDTO, response.getBody());
        verify(productUseCase).updateProduct(requestDTO);
    }

    @Test
    void createProduct_ValidationError() {
        // Arrange
        when(productUseCase.createProduct(any(ProductRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Validation error"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productController.createProduct(requestDTO));
        verify(productUseCase).createProduct(requestDTO);
    }

    @Test
    void getProductByUuid_NotFound() {
        // Arrange
        when(productUseCase.getProductByUuid(anyString()))
                .thenThrow(new IllegalArgumentException("Product not found"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productController.getProductByUuid("non-existent"));
        verify(productUseCase).getProductByUuid("non-existent");
    }

    @Test
    void getAllProducts_InvalidPagination() {
        // Arrange
        when(productUseCase.getAllProducts(anyInt(), anyInt()))
                .thenThrow(new IllegalArgumentException("Invalid pagination"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productController.getAllProducts(-1, 0));
        verify(productUseCase).getAllProducts(-1, 0);
    }

    @Test
    void deleteProduct_NotFound() {
        // Arrange
        doThrow(new IllegalArgumentException("Product not found"))
                .when(productUseCase).deleteProduct(anyString());

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productController.deleteProduct("non-existent"));
        verify(productUseCase).deleteProduct("non-existent");
    }

    @Test
    void updateProduct_NotFound() {
        // Arrange
        when(productUseCase.updateProduct(any(ProductRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Product not found"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> productController.updateProduct(requestDTO));
        verify(productUseCase).updateProduct(requestDTO);
    }
}
