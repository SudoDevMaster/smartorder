package com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.adapter;

import com.vulphex.smartorder.inventory.application.out.port.IProductClientUseCase;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response.ProductResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ProductClientAdapter implements IProductClientUseCase {
    private final RestClient restClient;

    @Value("${security.api.secret}")
    private String apiSecret;

    @Override
    public ProductResponseDTO getProductByUuid(String productUuid) {
        return restClient.get()
                .uri("/{uuid}", productUuid)
                .header("X-API-SECRET", apiSecret)
                .retrieve()
                .body(ProductResponseDTO.class);
    }
}
