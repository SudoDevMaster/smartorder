package com.vulphex.smartorder.product.infraestructure.adapter.in.rest.handler;


import com.vulphex.smartorder.product.domain.exception.OutOfStockException;
import com.vulphex.smartorder.product.infrastructure.adapter.in.rest.handler.RestControlAdvice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestControlAdviceTest {

    @InjectMocks
    private RestControlAdvice restControlAdvice;

    @Test
    void handleValidationExceptions_Success() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("product", "name", "Name is required");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleValidationExceptions(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Name is required", response.getBody().get("name"));
    }

    @Test
    void handleValidationExceptions_MultipleErrors_Success() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        List<FieldError> fieldErrors = List.of(
                new FieldError("product", "name", "Name is required"),
                new FieldError("product", "price", "Price must be positive")
        );

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleValidationExceptions(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Name is required", response.getBody().get("name"));
        assertEquals("Price must be positive", response.getBody().get("price"));
    }

    @Test
    void handleIllegalArgument_Success() {
        // Arrange
        String errorMessage = "Invalid argument provided";
        IllegalArgumentException ex = new IllegalArgumentException(errorMessage);

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleIllegalArgument(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(errorMessage, response.getBody().get("error"));
    }

    @Test
    void handleOutOfStock_Success() {
        // Arrange
        String errorMessage = "Product is out of stock";
        OutOfStockException ex = new OutOfStockException(errorMessage);

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOutOfStock(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(errorMessage, response.getBody().get("error"));
    }

    @Test
    void handleGeneric_Success() {
        // Arrange
        Exception ex = new RuntimeException("Unexpected error");

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleGeneric(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Error interno del servidor", response.getBody().get("error"));
    }

    @Test
    void handleValidationExceptions_NoErrors_Success() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleValidationExceptions(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void handleIllegalArgument_NullMessage_Success() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException();

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleIllegalArgument(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleOutOfStock_NullMessage_Success() {
        // Arrange
        OutOfStockException ex = new OutOfStockException(null);

        // Act
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOutOfStock(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
