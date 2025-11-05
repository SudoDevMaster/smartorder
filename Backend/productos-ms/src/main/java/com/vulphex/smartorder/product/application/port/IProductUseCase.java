package com.vulphex.smartorder.product.application.port;

import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.request.ProductRequestDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductPaginationResponseDTO;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.dto.response.ProductResponseDTO;

public interface IProductUseCase {

    ProductPaginationResponseDTO<?> getAllProducts(int page, int size);
    ProductResponseDTO getProductByUuid(String uuid);
    ProductResponseDTO createProduct(ProductRequestDTO requestDTO);
    ProductResponseDTO updateProduct(ProductRequestDTO requestDTO);
    void deleteProduct(String uuid);

}
