package com.vulphex.smartorder.inventory.infraestructure.adapter.out.rest.adapter;


import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.adapter.ProductClientAdapter;
import com.vulphex.smartorder.inventory.infrastructure.adapter.out.rest.dto.response.ProductResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductClientAdapterTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @InjectMocks
    private ProductClientAdapter productClientAdapter;

    private final String apiSecret = "test-api-secret";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(productClientAdapter, "apiSecret", apiSecret);
    }

    @Test
    void whenGetProductByUuid_thenSuccess() {
        // Given
        String productUuid = "test-uuid";
        ProductResponseDTO expectedResponse = ProductResponseDTO.builder()
                .uuid(productUuid)
                .name("Test Product")
                .description("Test Description")
                .price(100.0)
                .build();

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/{uuid}", productUuid)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-API-SECRET", apiSecret)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(ProductResponseDTO.class)).thenReturn(expectedResponse);

        // When
        ProductResponseDTO result = productClientAdapter.getProductByUuid(productUuid);

        // Then
        assertNotNull(result);
        assertEquals(productUuid, result.getUuid());
        assertEquals("Test Product", result.getName());
        assertEquals("Test Description", result.getDescription());
        assertEquals(100.0, result.getPrice());

        verify(restClient).get();
        verify(requestHeadersUriSpec).uri("/{uuid}", productUuid);
        verify(requestHeadersSpec).header("X-API-SECRET", apiSecret);
        verify(requestHeadersSpec).retrieve();
        verify(responseSpec).body(ProductResponseDTO.class);
    }

    @Test
    void whenGetProductByUuid_withRestClientError_thenThrowException() {
        // Given
        String productUuid = "test-uuid";

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/{uuid}", productUuid)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-API-SECRET", apiSecret)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenThrow(new RuntimeException("API Error"));

        // When/Then
        assertThrows(RuntimeException.class, () -> productClientAdapter.getProductByUuid(productUuid));

        verify(restClient).get();
        verify(requestHeadersUriSpec).uri("/{uuid}", productUuid);
        verify(requestHeadersSpec).header("X-API-SECRET", apiSecret);
        verify(requestHeadersSpec).retrieve();
        verify(responseSpec, never()).body((Class<?>) any());
    }

    @Test
    void whenGetProductByUuid_withNullResponse_thenReturnNull() {
        // Given
        String productUuid = "test-uuid";

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/{uuid}", productUuid)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header("X-API-SECRET", apiSecret)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(ProductResponseDTO.class)).thenReturn(null);

        // When
        ProductResponseDTO result = productClientAdapter.getProductByUuid(productUuid);

        // Then
        assertNull(result);

        verify(restClient).get();
        verify(requestHeadersUriSpec).uri("/{uuid}", productUuid);
        verify(requestHeadersSpec).header("X-API-SECRET", apiSecret);
        verify(requestHeadersSpec).retrieve();
        verify(responseSpec).body(ProductResponseDTO.class);
    }
}
