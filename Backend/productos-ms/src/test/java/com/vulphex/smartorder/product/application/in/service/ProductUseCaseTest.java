package com.vulphex.smartorder.product.application.in.service;

import com.vulphex.smartorder.product.application.service.ProductUseCase;
import com.vulphex.smartorder.product.domain.model.Product;
import com.vulphex.smartorder.product.domain.port.IProductService;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductPaginationResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.mapper.IProductMapper;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.repository.IProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    @Mock
    private IProductService productService;
    @Mock
    private IProductMapper productMapper;
    @Mock
    private IProductRepository productRepository;

    @InjectMocks
    private ProductUseCase productUseCase;

    private ProductRequestDTO requestDTO;
    private Product product;
    private ProductEntity productEntity;
    private ProductResponseDTO responseDTO;
    private final String UUID = "test-uuid";

    @BeforeEach
    void setUp() {
        requestDTO = new ProductRequestDTO();
        product = Product.builder()
                .id("1")
                .uuid(UUID)
                .name("Sample Product")
                .description("This is a sample product description.")
                .category("Sample Category")
                .attributes(Map.of("color", "red", "size", "M"))
                .price(99.99)
                .quantity(50.0)
                .createdAt(Instant.now())
                .build();
        productEntity = new ProductEntity();
        responseDTO = ProductResponseDTO.builder()
                .uuid(UUID)
                .name("Sample Name")
                .description("Sample Description")
                .category("Sample Category")
                .price(99.99)
                .quantity(10.0)
                .createdAt(Instant.now())
                .build();
        // Configurar datos básicos
        productEntity.setUuid(UUID);
        responseDTO.setUuid(UUID);
    }

    @Test
    void getAllProducts_Success() {
        // Arrange
        List<ProductEntity> productList = List.of(productEntity);
        Page<ProductEntity> productPage = new PageImpl<>(productList);
        ProductPaginationResponseDTO<ProductResponseDTO> expectedResponse = ProductPaginationResponseDTO.<ProductResponseDTO>builder()
                .content(List.of(responseDTO))
                .page(0)
                .size(10)
                .totalElements(1L)
                .totalPages(1)
                .build();

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);
        when(productMapper.toPaginationResponse(any())).thenReturn(expectedResponse);

        // Act
        ProductPaginationResponseDTO<?> result = productUseCase.getAllProducts(0, 10);

        // Assert
        assertNotNull(result);
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    void getAllProducts_InvalidPage_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                productUseCase.getAllProducts(-1, 10)
        );
    }

    @Test
    void getProductByUuid_Success() {
        // Arrange
        when(productRepository.existsByUuid(UUID)).thenReturn(true);
        when(productRepository.findByUuid(UUID)).thenReturn(Optional.of(productEntity));
        when(productMapper.toDomain(productEntity)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDTO);

        // Act
        ProductResponseDTO result = productUseCase.getProductByUuid(UUID);

        // Assert
        assertNotNull(result);
        assertEquals(UUID, result.getUuid());
        verify(productRepository).findByUuid(UUID);
    }

    @Test
    void getProductByUuid_NotFound_ThrowsException() {
        // Arrange
        when(productRepository.existsByUuid(UUID)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                productUseCase.getProductByUuid(UUID)
        );
    }

    @Test
    void createProduct_Success() {
        // Arrange
        when(productMapper.toDomain(requestDTO)).thenReturn(product);
        when(productService.createProduct(product)).thenReturn(product);
        when(productMapper.toEntity(product)).thenReturn(productEntity);
        when(productRepository.save(productEntity)).thenReturn(productEntity);
        when(productMapper.toDomain(productEntity)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDTO);

        // Act
        ProductResponseDTO result = productUseCase.createProduct(requestDTO);

        // Assert
        assertNotNull(result);
        verify(productRepository).save(any());
    }

    @Test
    void updateProduct_Success() {
        // Arrange
        when(productMapper.toDomain(requestDTO)).thenReturn(product);
        when(productRepository.existsByUuid(UUID)).thenReturn(true);
        when(productRepository.findByUuid(UUID)).thenReturn(Optional.of(productEntity));
        when(productMapper.toDomain(productEntity)).thenReturn(product);
        when(productService.updateProduct(any(), any())).thenReturn(product);
        when(productMapper.toEntity(product)).thenReturn(productEntity);
        when(productRepository.save(productEntity)).thenReturn(productEntity);
        when(productMapper.toResponse(product)).thenReturn(responseDTO);

        // Act
        ProductResponseDTO result = productUseCase.updateProduct(requestDTO);

        // Assert
        assertNotNull(result);
        verify(productRepository).save(any());
    }

    @Test
    void deleteProduct_Success() {
        // Arrange
        when(productRepository.existsByUuid(UUID)).thenReturn(true);

        // Act
        productUseCase.deleteProduct(UUID);

        // Assert
        verify(productRepository).deleteByUuid(UUID);
    }

    @Test
    void deleteProduct_NotFound_ThrowsException() {
        // Arrange
        when(productRepository.existsByUuid(UUID)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                productUseCase.deleteProduct(UUID)
        );
    }
}
