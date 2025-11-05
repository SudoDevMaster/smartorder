package com.vulphex.smartorder.inventory.application.out.port;

import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response.ProductResponseDTO;

public interface IProductClientUseCase {
    ProductResponseDTO getProductByUuid(String productUuid);
}
