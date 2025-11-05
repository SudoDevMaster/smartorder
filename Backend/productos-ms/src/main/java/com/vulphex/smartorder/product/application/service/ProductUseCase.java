package com.vulphex.smartorder.product.application.service;

import com.vulphex.smartorder.product.application.port.IProductUseCase;
import com.vulphex.smartorder.product.domain.model.Product;
import com.vulphex.smartorder.product.domain.port.IProductService;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductPaginationResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.mapper.IProductMapper;
import com.vulphex.smartorder.product.infrastructure.adapter.out.persistence.repository.IProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductUseCase implements IProductUseCase {
    private final IProductService productService;
    private final IProductMapper productMapper;
    private final IProductRepository productRepository;

    @Override
    public ProductPaginationResponseDTO<?> getAllProducts(int page, int size) {
        validatePageable(page, size);
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        return productMapper.toPaginationResponse(productRepository.findAll(pageable));
    }

    @Override
    public ProductResponseDTO getProductByUuid(String uuid) {
        validateUUID(uuid);
        validateProductExists(uuid);
        return productMapper.toResponse(productMapper.toDomain(
                        productRepository.findByUuid(uuid).orElseThrow()));
    }

    @Override
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        Product product = productMapper.toDomain(requestDTO);
        return productMapper.toResponse(
                productMapper.toDomain(
                        productRepository.save(
                                productMapper.toEntity(
                                        productService.createProduct(product)
                                ))));
    }

    @Override
    @Transactional
    public ProductResponseDTO updateProduct(ProductRequestDTO requestDTO) {
        Product productForUpdate = productMapper.toDomain(requestDTO);
        validateProductExists(productForUpdate.getUuid());
        Product productExist = productMapper.toDomain(productRepository.findByUuid(productForUpdate.getUuid()).orElseThrow());
        return productMapper.toResponse(
                productMapper.toDomain(
                        productRepository.save(
                                productMapper.toEntity(
                                        productService.updateProduct(productExist, productForUpdate)
                                ))));
    }

    @Override
    @Transactional
    public void deleteProduct(String uuid) {
        validateProductExists(uuid);
        productRepository.deleteByUuid(uuid);
    }

    private void validateProductExists(String uuid) {
        if (!productRepository.existsByUuid(uuid)) {
            throw new IllegalArgumentException("Product with UUID " + uuid + " does not exist.");
        }
    }

    private void validateUUID(String uuid) {
        if (uuid == null || uuid.isEmpty()) {
            throw new IllegalArgumentException("UUID cannot be null or empty.");
        }
    }

    private void validatePageable(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must not be less than zero.");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero.");
        }
    }

}
